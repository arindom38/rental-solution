package com.rentalsolution.application.port.out;

import com.rentalsolution.domain.model.Property;
import com.rentalsolution.domain.model.PropertySourceListing;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertyRepositoryPort {

    Optional<Property> findById(UUID id);

    Optional<Property> findByCanonicalKey(String canonicalKey);

    Property save(Property property);

    PropertySourceListing saveSourceListing(PropertySourceListing listing);

    Optional<PropertySourceListing> findSourceListing(String source, String externalId);

    List<PropertySourceListing> findActiveListingsByPropertyId(UUID propertyId);

    RentStatsResult computeRentStats(String suburb, String postcode, String state, String propertyType, Integer bedrooms);

    record RentStatsResult(
            Double average,
            Double median,
            Integer min,
            Integer max,
            Long count
    ) {}
}
