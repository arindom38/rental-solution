package com.rentalsolution.application.service;

import com.rentalsolution.application.port.out.PropertyIngestionPort;
import com.rentalsolution.application.port.out.PropertySearchPort;
import com.rentalsolution.domain.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PropertyIngestionService {

    private final DeduplicationService deduplicationService;
    private final PropertySearchPort propertySearchPort;

    public void ingest(PropertyIngestionPort source, String state) {
        log.info("Starting ingestion from {} for state {}", source.getSource(), state);
        int page = 1;
        int total = 0;

        while (true) {
            List<RawListing> rawListings = source.fetchRentalListings(state, page);
            if (rawListings.isEmpty()) break;

            for (RawListing raw : rawListings) {
                try {
                    Property candidateProperty = toCanonicalProperty(raw);
                    PropertySourceListing sourceListing = toSourceListing(raw);
                    Property saved = deduplicationService.deduplicateAndSave(candidateProperty, sourceListing);
                    propertySearchPort.index(saved);
                    total++;
                } catch (Exception e) {
                    log.error("Failed to process listing {} from {}: {}", raw.getExternalId(), source.getSource(), e.getMessage());
                }
            }

            page++;
        }

        log.info("Ingestion complete from {} for state {}. Processed {} listings.", source.getSource(), state, total);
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
                .createdAt(now)
                .updatedAt(now)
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
