package com.rentalsolution.application.service;

import com.rentalsolution.application.port.out.PropertyRepositoryPort;
import com.rentalsolution.domain.model.Property;
import com.rentalsolution.domain.model.PropertySourceListing;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeduplicationService {

    private final PropertyRepositoryPort propertyRepository;

    @Transactional
    public Property deduplicateAndSave(Property incomingProperty, PropertySourceListing incomingListing) {
        String canonicalKey = incomingProperty.getAddress().toCanonicalKey();

        Optional<PropertySourceListing> existingListing = propertyRepository
                .findSourceListing(incomingListing.getSource().name(), incomingListing.getExternalId());

        if (existingListing.isPresent()) {
            log.debug("Updating existing listing {} from {}", incomingListing.getExternalId(), incomingListing.getSource());
            propertyRepository.saveSourceListing(incomingListing);
            return propertyRepository.findById(existingListing.get().getPropertyId()).orElseThrow();
        }

        Optional<Property> existingProperty = propertyRepository.findByCanonicalKey(canonicalKey);

        if (existingProperty.isPresent()) {
            log.info("Matched existing property {} via canonical key from new source {}", existingProperty.get().getId(), incomingListing.getSource());
            PropertySourceListing newListing = PropertySourceListing.builder()
                    .id(incomingListing.getId())
                    .propertyId(existingProperty.get().getId())
                    .source(incomingListing.getSource())
                    .externalId(incomingListing.getExternalId())
                    .listingUrl(incomingListing.getListingUrl())
                    .weeklyRent(incomingListing.getWeeklyRent())
                    .bond(incomingListing.getBond())
                    .availableFrom(incomingListing.getAvailableFrom())
                    .description(incomingListing.getDescription())
                    .images(incomingListing.getImages())
                    .agentName(incomingListing.getAgentName())
                    .agencyName(incomingListing.getAgencyName())
                    .agentPhone(incomingListing.getAgentPhone())
                    .active(incomingListing.isActive())
                    .listedAt(incomingListing.getListedAt())
                    .updatedAt(incomingListing.getUpdatedAt())
                    .inspections(incomingListing.getInspections())
                    .build();
            propertyRepository.saveSourceListing(newListing);
            return existingProperty.get();
        }

        log.info("Creating new canonical property for address key: {}", canonicalKey);
        Property savedProperty = propertyRepository.save(Property.builder()
                .id(incomingProperty.getId())
                .canonicalAddressKey(canonicalKey)
                .address(incomingProperty.getAddress())
                .propertyType(incomingProperty.getPropertyType())
                .bedrooms(incomingProperty.getBedrooms())
                .bathrooms(incomingProperty.getBathrooms())
                .carSpaces(incomingProperty.getCarSpaces())
                .landAreaSqm(incomingProperty.getLandAreaSqm())
                .internalAreaSqm(incomingProperty.getInternalAreaSqm())
                .features(incomingProperty.getFeatures())
                .primarySource(incomingListing.getSource())
                .createdAt(incomingProperty.getCreatedAt())
                .updatedAt(incomingProperty.getUpdatedAt())
                .build());

        propertyRepository.saveSourceListing(PropertySourceListing.builder()
                .id(incomingListing.getId())
                .propertyId(savedProperty.getId())
                .source(incomingListing.getSource())
                .externalId(incomingListing.getExternalId())
                .listingUrl(incomingListing.getListingUrl())
                .weeklyRent(incomingListing.getWeeklyRent())
                .bond(incomingListing.getBond())
                .availableFrom(incomingListing.getAvailableFrom())
                .description(incomingListing.getDescription())
                .images(incomingListing.getImages())
                .agentName(incomingListing.getAgentName())
                .agencyName(incomingListing.getAgencyName())
                .agentPhone(incomingListing.getAgentPhone())
                .active(incomingListing.isActive())
                .listedAt(incomingListing.getListedAt())
                .updatedAt(incomingListing.getUpdatedAt())
                .inspections(incomingListing.getInspections())
                .build());

        return savedProperty;
    }
}
