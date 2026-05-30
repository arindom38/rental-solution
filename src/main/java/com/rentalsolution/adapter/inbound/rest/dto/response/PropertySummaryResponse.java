package com.rentalsolution.adapter.inbound.rest.dto.response;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class PropertySummaryResponse {
    String id;
    String displayAddress;
    String suburb;
    String postcode;
    String state;
    String propertyType;
    Integer bedrooms;
    Integer bathrooms;
    Integer carSpaces;
    Integer weeklyRent;
    Integer bond;
    String availableFrom;
    String primarySource;
    String listingUrl;
    List<String> images;
    String agencyName;
    boolean petFriendly;
    boolean furnished;
    List<String> availableOnSources;
    String listedAt;
}
