package com.rentalsolution.adapter.inbound.rest;

import com.rentalsolution.adapter.outbound.source.domain.DomainIngestionAdapter;
import com.rentalsolution.adapter.outbound.source.scraper.RealEstateScraperAdapter;
import com.rentalsolution.application.port.out.PropertySearchPort;
import com.rentalsolution.application.service.DeduplicationService;
import com.rentalsolution.application.service.PropertyIngestionService;
import com.rentalsolution.domain.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PropertyIngestionService ingestionService;
    private final DomainIngestionAdapter domainIngestionAdapter;
    private final RealEstateScraperAdapter realEstateScraperAdapter;
    private final DeduplicationService deduplicationService;
    private final PropertySearchPort propertySearchPort;

    private static final List<String> ALL_STATES = List.of("NSW", "VIC", "QLD", "WA", "SA", "TAS", "ACT", "NT");

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> triggerIngestion(
            @RequestParam(defaultValue = "domain") String source,
            @RequestParam(required = false) String state) {

        List<String> targetStates = state != null ? List.of(state.toUpperCase()) : ALL_STATES;

        CompletableFuture.runAsync(() -> {
            for (String s : targetStates) {
                try {
                    switch (source.toLowerCase()) {
                        case "domain"     -> ingestionService.ingest(domainIngestionAdapter, s);
                        case "realestate" -> ingestionService.ingest(realEstateScraperAdapter, s);
                        case "all" -> {
                            ingestionService.ingest(domainIngestionAdapter, s);
                            ingestionService.ingest(realEstateScraperAdapter, s);
                        }
                        default -> log.warn("Unknown source: {}", source);
                    }
                } catch (Exception e) {
                    log.error("Manual ingestion failed for source={} state={}: {}", source, s, e.getMessage());
                }
            }
        });

        return ResponseEntity.accepted().body(Map.of(
                "message", "Ingestion triggered asynchronously",
                "source", source,
                "states", targetStates,
                "triggeredAt", LocalDateTime.now().toString()
        ));
    }

    @PostMapping("/seed")
    public ResponseEntity<Map<String, Object>> seedSampleData() {
        List<RawListing> samples = buildSampleListings();
        int count = 0;
        for (RawListing raw : samples) {
            try {
                PropertySourceListing listing = toSourceListing(raw);
                Property canonical = toCanonicalProperty(raw);
                Property saved = deduplicationService.deduplicateAndSave(canonical, listing);
                propertySearchPort.index(saved);
                count++;
            } catch (Exception e) {
                log.error("Failed to seed listing: {}", e.getMessage());
            }
        }
        return ResponseEntity.ok(Map.of(
                "message", "Seed complete",
                "inserted", count
        ));
    }

    private List<RawListing> buildSampleListings() {
        return List.of(
            RawListing.builder()
                .address(Address.builder().streetNumber("10").streetName("Collins Street")
                    .suburb("Melbourne").postcode("3000").state("VIC")
                    .displayAddress("10 Collins Street, Melbourne VIC 3000")
                    .latitude(-37.8136).longitude(144.9631).build())
                .propertyType(PropertyType.APARTMENT).bedrooms(2).bathrooms(1).carSpaces(1)
                .features(Features.builder().airConditioning(true).petFriendly(false).furnished(false).build())
                .source(ListingSource.DOMAIN).externalId("SEED-001")
                .listingUrl("https://domain.com.au/SEED-001")
                .weeklyRent(600).bond(2400).availableFrom(LocalDate.now().plusDays(7))
                .description("Modern 2-bed apartment in the CBD with city views.")
                .images(List.of("https://via.placeholder.com/800x600?text=Image1",
                                "https://via.placeholder.com/800x600?text=Image2",
                                "https://via.placeholder.com/800x600?text=Image3"))
                .agentName("Jane Smith").agencyName("Ray White Melbourne").agentPhone("0400000001")
                .listedAt(LocalDateTime.now().minusDays(3))
                .inspections(List.of(
                    Inspection.builder().startTime(LocalDateTime.now().plusDays(2).withHour(10))
                        .endTime(LocalDateTime.now().plusDays(2).withHour(10).withMinute(30)).build()))
                .build(),

            RawListing.builder()
                .address(Address.builder().streetNumber("45").streetName("Fitzroy Street")
                    .suburb("Fitzroy").postcode("3065").state("VIC")
                    .displayAddress("45 Fitzroy Street, Fitzroy VIC 3065")
                    .latitude(-37.7993).longitude(144.9784).build())
                .propertyType(PropertyType.HOUSE).bedrooms(3).bathrooms(2).carSpaces(2)
                .features(Features.builder().airConditioning(true).petFriendly(true).furnished(false).garden(true).build())
                .source(ListingSource.DOMAIN).externalId("SEED-002")
                .listingUrl("https://domain.com.au/SEED-002")
                .weeklyRent(850).bond(3400).availableFrom(LocalDate.now().plusDays(14))
                .description("Spacious 3-bed family home with garden, pet friendly.")
                .images(List.of("https://via.placeholder.com/800x600?text=House1",
                                "https://via.placeholder.com/800x600?text=House2"))
                .agentName("Tom Brown").agencyName("hockingstuart").agentPhone("0400000002")
                .listedAt(LocalDateTime.now().minusDays(1))
                .inspections(List.of(
                    Inspection.builder().startTime(LocalDateTime.now().plusDays(3).withHour(11))
                        .endTime(LocalDateTime.now().plusDays(3).withHour(11).withMinute(30)).build()))
                .build(),

            RawListing.builder()
                .address(Address.builder().streetNumber("8").streetName("Park Street")
                    .suburb("South Yarra").postcode("3141").state("VIC")
                    .displayAddress("8 Park Street, South Yarra VIC 3141")
                    .latitude(-37.8413).longitude(144.9939).build())
                .propertyType(PropertyType.UNIT).bedrooms(1).bathrooms(1).carSpaces(0)
                .features(Features.builder().furnished(true).petFriendly(false).airConditioning(true).build())
                .source(ListingSource.DOMAIN).externalId("SEED-003")
                .listingUrl("https://domain.com.au/SEED-003")
                .weeklyRent(450).bond(1800).availableFrom(LocalDate.now())
                .description("Furnished studio unit in South Yarra, walk to Chapel St.")
                .images(List.of("https://via.placeholder.com/800x600?text=Unit1"))
                .agentName("Sarah Lee").agencyName("Barry Plant").agentPhone("0400000003")
                .listedAt(LocalDateTime.now().minusDays(5))
                .inspections(List.of())
                .build(),

            RawListing.builder()
                .address(Address.builder().streetNumber("22").streetName("George Street")
                    .suburb("Sydney").postcode("2000").state("NSW")
                    .displayAddress("22 George Street, Sydney NSW 2000")
                    .latitude(-33.8688).longitude(151.2093).build())
                .propertyType(PropertyType.APARTMENT).bedrooms(2).bathrooms(2).carSpaces(1)
                .features(Features.builder().airConditioning(true).pool(true).furnished(false).build())
                .source(ListingSource.DOMAIN).externalId("SEED-004")
                .listingUrl("https://domain.com.au/SEED-004")
                .weeklyRent(950).bond(3800).availableFrom(LocalDate.now().plusDays(10))
                .description("Luxury 2-bed in Sydney CBD with pool and gym access.")
                .images(List.of("https://via.placeholder.com/800x600?text=Sydney1",
                                "https://via.placeholder.com/800x600?text=Sydney2"))
                .agentName("Mike Chen").agencyName("LJ Hooker Sydney").agentPhone("0400000004")
                .listedAt(LocalDateTime.now().minusDays(2))
                .inspections(List.of(
                    Inspection.builder().startTime(LocalDateTime.now().plusDays(4).withHour(12))
                        .endTime(LocalDateTime.now().plusDays(4).withHour(12).withMinute(30)).build()))
                .build()
        );
    }

    private Property toCanonicalProperty(RawListing raw) {
        LocalDateTime now = LocalDateTime.now();
        return Property.builder()
                .id(UUID.randomUUID())
                .canonicalAddressKey(raw.getAddress().toCanonicalKey())
                .address(raw.getAddress())
                .propertyType(raw.getPropertyType())
                .bedrooms(raw.getBedrooms())
                .bathrooms(raw.getBathrooms())
                .carSpaces(raw.getCarSpaces())
                .landAreaSqm(raw.getLandAreaSqm())
                .internalAreaSqm(raw.getInternalAreaSqm())
                .features(raw.getFeatures())
                .primarySource(raw.getSource())
                .createdAt(now).updatedAt(now)
                .build();
    }

    private PropertySourceListing toSourceListing(RawListing raw) {
        return PropertySourceListing.builder()
                .id(UUID.randomUUID())
                .source(raw.getSource())
                .externalId(raw.getExternalId())
                .listingUrl(raw.getListingUrl())
                .weeklyRent(raw.getWeeklyRent())
                .bond(raw.getBond())
                .availableFrom(raw.getAvailableFrom())
                .description(raw.getDescription())
                .images(raw.getImages())
                .agentName(raw.getAgentName())
                .agencyName(raw.getAgencyName())
                .agentPhone(raw.getAgentPhone())
                .active(true)
                .listedAt(raw.getListedAt())
                .updatedAt(LocalDateTime.now())
                .inspections(raw.getInspections())
                .build();
    }
}
