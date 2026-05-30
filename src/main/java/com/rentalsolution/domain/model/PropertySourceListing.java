package com.rentalsolution.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Value
@Builder
public class PropertySourceListing {
    UUID id;
    UUID propertyId;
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
    boolean active;
    LocalDateTime listedAt;
    LocalDateTime updatedAt;
    List<Inspection> inspections;
}
