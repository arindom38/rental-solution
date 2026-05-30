package com.rentalsolution.adapter.outbound.source.domain;

import com.rentalsolution.adapter.outbound.source.domain.dto.DomainListingResponse;
import com.rentalsolution.domain.model.*;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class DomainListingMapper {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;
    private static final int MAX_IMAGES = 20;

    public Optional<RawListing> toRawListing(DomainListingResponse response) {
        if (response == null || response.getListing() == null) return Optional.empty();

        DomainListingResponse.Listing listing = response.getListing();
        DomainListingResponse.PropertyDetails pd = listing.getPropertyDetails();
        if (pd == null || pd.getSuburb() == null) return Optional.empty();

        Address address = Address.builder()
                .streetNumber(pd.getStreetNumber())
                .streetName(pd.getStreet())
                .suburb(pd.getSuburb())
                .postcode(pd.getPostCode())
                .state(pd.getState())
                .displayAddress(pd.getDisplayableAddress())
                .latitude(pd.getLatitude())
                .longitude(pd.getLongitude())
                .build();

        Features features = mapFeatures(pd.getFeatures());
        List<String> images = extractImages(listing.getMedia());
        List<Inspection> inspections = mapInspections(listing.getInspectionDetails());

        String agentName = null;
        String agencyName = null;
        String agentPhone = null;
        if (listing.getAdvertiser() != null) {
            agencyName = listing.getAdvertiser().getName();
            if (listing.getAdvertiser().getContact() != null) {
                agentName = listing.getAdvertiser().getContact().getName();
                agentPhone = listing.getAdvertiser().getContact().getPhone();
            }
        }

        Integer weeklyRent = null;
        Integer bond = null;
        if (listing.getPriceDetails() != null) {
            weeklyRent = listing.getPriceDetails().getPrice();
            bond = listing.getPriceDetails().getBond();
        }

        return Optional.of(RawListing.builder()
                .address(address)
                .propertyType(mapPropertyType(pd.getPropertyType()))
                .bedrooms(pd.getBedrooms())
                .bathrooms(pd.getBathrooms())
                .carSpaces(pd.getCarspaces())
                .landAreaSqm(pd.getLandArea())
                .internalAreaSqm(pd.getBuildingArea())
                .features(features)
                .source(ListingSource.DOMAIN)
                .externalId(String.valueOf(listing.getId()))
                .listingUrl("https://www.domain.com.au/" + listing.getId())
                .weeklyRent(weeklyRent)
                .bond(bond)
                .availableFrom(parseDate(listing.getDateAvailable()))
                .description(listing.getSummaryDescription())
                .images(images)
                .agentName(agentName)
                .agencyName(agencyName)
                .agentPhone(agentPhone)
                .listedAt(parseDateTime(listing.getDatePosted()))
                .inspections(inspections)
                .build());
    }

    private PropertyType mapPropertyType(String type) {
        if (type == null) return PropertyType.OTHER;
        return switch (type.toLowerCase()) {
            case "house" -> PropertyType.HOUSE;
            case "apartment", "flat" -> PropertyType.APARTMENT;
            case "unit" -> PropertyType.UNIT;
            case "townhouse" -> PropertyType.TOWNHOUSE;
            case "villa" -> PropertyType.VILLA;
            case "studio" -> PropertyType.STUDIO;
            case "duplex" -> PropertyType.DUPLEX;
            case "terrace" -> PropertyType.TERRACE;
            default -> PropertyType.OTHER;
        };
    }

    private Features mapFeatures(List<String> featureList) {
        if (featureList == null) return Features.builder().build();
        List<String> lower = featureList.stream().map(String::toLowerCase).collect(Collectors.toList());
        return Features.builder()
                .airConditioning(lower.stream().anyMatch(f -> f.contains("air conditioning") || f.contains("air-conditioning")))
                .heating(lower.stream().anyMatch(f -> f.contains("heating")))
                .pool(lower.stream().anyMatch(f -> f.contains("pool")))
                .garage(lower.stream().anyMatch(f -> f.contains("garage")))
                .balcony(lower.stream().anyMatch(f -> f.contains("balcony")))
                .garden(lower.stream().anyMatch(f -> f.contains("garden") || f.contains("courtyard")))
                .dishwasher(lower.stream().anyMatch(f -> f.contains("dishwasher")))
                .builtInWardrobes(lower.stream().anyMatch(f -> f.contains("built-in") || f.contains("built in wardrobe")))
                .ensuite(lower.stream().anyMatch(f -> f.contains("ensuite")))
                .study(lower.stream().anyMatch(f -> f.contains("study")))
                .furnished(lower.stream().anyMatch(f -> f.contains("furnished")))
                .petFriendly(lower.stream().anyMatch(f -> f.contains("pet")))
                .build();
    }

    private List<String> extractImages(List<DomainListingResponse.Media> media) {
        if (media == null) return Collections.emptyList();
        return media.stream()
                .filter(m -> "photo".equalsIgnoreCase(m.getCategory()))
                .map(DomainListingResponse.Media::getUrl)
                .limit(MAX_IMAGES)
                .collect(Collectors.toList());
    }

    private List<Inspection> mapInspections(List<DomainListingResponse.InspectionTime> times) {
        if (times == null) return Collections.emptyList();
        return times.stream()
                .filter(t -> t.getOpenedTime() != null && t.getClosedTime() != null)
                .map(t -> Inspection.builder()
                        .startTime(parseDateTime(t.getOpenedTime()))
                        .endTime(parseDateTime(t.getClosedTime()))
                        .build())
                .collect(Collectors.toList());
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null) return null;
        try {
            return LocalDateTime.parse(value, DATE_FORMATTER);
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null) return null;
        try {
            return LocalDate.parse(value.substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }
}
