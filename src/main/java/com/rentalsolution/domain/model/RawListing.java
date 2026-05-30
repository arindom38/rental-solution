package com.rentalsolution.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Compound value returned by source adapters before deduplication.
 * Carries both property-level data and source-specific listing data.
 */
@Value
@Builder
public class RawListing {
    // Property-level (used for deduplication and canonical record)
    Address address;
    PropertyType propertyType;
    Integer bedrooms;
    Integer bathrooms;
    Integer carSpaces;
    Integer landAreaSqm;
    Integer internalAreaSqm;
    Features features;

    // Source-specific listing data
    ListingSource source;
    String externalId;
    String listingUrl;
    Integer weeklyRent;
    Integer bond;
    LocalDate availableFrom;
    String description;
    List<String> images;
    String agentName;
    String agencyName;
    String agentPhone;
    LocalDateTime listedAt;
    List<Inspection> inspections;
}
