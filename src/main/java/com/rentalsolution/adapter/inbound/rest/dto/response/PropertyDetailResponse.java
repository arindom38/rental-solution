package com.rentalsolution.adapter.inbound.rest.dto.response;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class PropertyDetailResponse {
    String id;

    AddressResponse address;

    String propertyType;
    Integer bedrooms;
    Integer bathrooms;
    Integer carSpaces;
    Integer landAreaSqm;
    Integer internalAreaSqm;

    FeaturesResponse features;

    PrimaryListingResponse primaryListing;

    // Cross-domain links — availability on other sources
    List<SourceLinkResponse> availableOn;

    @Value
    @Builder
    public static class AddressResponse {
        String streetNumber;
        String streetName;
        String suburb;
        String postcode;
        String state;
        String displayAddress;
        Double latitude;
        Double longitude;
    }

    @Value
    @Builder
    public static class FeaturesResponse {
        boolean airConditioning;
        boolean heating;
        boolean pool;
        boolean garage;
        boolean balcony;
        boolean garden;
        boolean dishwasher;
        boolean builtInWardrobes;
        boolean ensuite;
        boolean study;
        boolean furnished;
        boolean petFriendly;
        boolean waterViews;
        boolean cityViews;
    }

    @Value
    @Builder
    public static class PrimaryListingResponse {
        String source;
        String listingUrl;
        Integer weeklyRent;
        Integer bond;
        String availableFrom;
        String agentName;
        String agencyName;
        String agentPhone;
        List<String> images;           // max 3
        String description;
        List<InspectionResponse> inspections;
        String listedAt;
    }
}
