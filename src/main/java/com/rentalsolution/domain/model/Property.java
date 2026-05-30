package com.rentalsolution.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class Property {
    UUID id;
    String canonicalAddressKey;
    Address address;
    PropertyType propertyType;
    Integer bedrooms;
    Integer bathrooms;
    Integer carSpaces;
    Integer landAreaSqm;
    Integer internalAreaSqm;
    Features features;
    ListingSource primarySource;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    List<PropertySourceListing> sourceListings;
}
