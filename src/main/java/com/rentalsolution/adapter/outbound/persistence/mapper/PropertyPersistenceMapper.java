package com.rentalsolution.adapter.outbound.persistence.mapper;

import com.rentalsolution.adapter.outbound.persistence.entity.PropertyEntity;
import com.rentalsolution.adapter.outbound.persistence.entity.PropertyInspectionEntity;
import com.rentalsolution.adapter.outbound.persistence.entity.PropertySourceListingEntity;
import com.rentalsolution.domain.model.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class PropertyPersistenceMapper {

    public Property toDomain(PropertyEntity entity) {
        List<PropertySourceListing> listings = Optional.ofNullable(entity.getSourceListings())
                .orElse(Collections.emptyList())
                .stream()
                .map(this::toSourceListingDomain)
                .collect(Collectors.toList());

        return Property.builder()
                .id(entity.getId())
                .canonicalAddressKey(entity.getCanonicalAddressKey())
                .address(Address.builder()
                        .streetNumber(entity.getStreetNumber())
                        .streetName(entity.getStreetName())
                        .suburb(entity.getSuburb())
                        .postcode(entity.getPostcode())
                        .state(entity.getState())
                        .displayAddress(entity.getDisplayAddress())
                        .latitude(entity.getGeoLat())
                        .longitude(entity.getGeoLng())
                        .build())
                .propertyType(entity.getPropertyType() != null
                        ? PropertyType.valueOf(entity.getPropertyType().name()) : null)
                .bedrooms(entity.getBedrooms())
                .bathrooms(entity.getBathrooms())
                .carSpaces(entity.getCarSpaces())
                .landAreaSqm(entity.getLandAreaSqm())
                .internalAreaSqm(entity.getInternalAreaSqm())
                .features(mapFeatures(entity.getFeatures()))
                .primarySource(entity.getPrimarySource() != null
                        ? ListingSource.valueOf(entity.getPrimarySource().name()) : null)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .sourceListings(listings)
                .build();
    }

    public PropertyEntity toEntity(Property domain) {
        return PropertyEntity.builder()
                .id(domain.getId())
                .canonicalAddressKey(domain.getCanonicalAddressKey())
                .streetNumber(domain.getAddress().getStreetNumber())
                .streetName(domain.getAddress().getStreetName())
                .suburb(domain.getAddress().getSuburb())
                .postcode(domain.getAddress().getPostcode())
                .state(domain.getAddress().getState())
                .displayAddress(domain.getAddress().getDisplayAddress())
                .geoLat(domain.getAddress().getLatitude())
                .geoLng(domain.getAddress().getLongitude())
                .propertyType(domain.getPropertyType() != null
                        ? PropertyEntity.PropertyTypeEntity.valueOf(domain.getPropertyType().name()) : null)
                .bedrooms(domain.getBedrooms())
                .bathrooms(domain.getBathrooms())
                .carSpaces(domain.getCarSpaces())
                .landAreaSqm(domain.getLandAreaSqm())
                .internalAreaSqm(domain.getInternalAreaSqm())
                .features(featuresToMap(domain.getFeatures()))
                .primarySource(domain.getPrimarySource() != null
                        ? PropertyEntity.ListingSourceEntity.valueOf(domain.getPrimarySource().name()) : null)
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public PropertySourceListing toSourceListingDomain(PropertySourceListingEntity entity) {
        List<Inspection> inspections = Optional.ofNullable(entity.getInspections())
                .orElse(Collections.emptyList())
                .stream()
                .map(i -> Inspection.builder()
                        .id(i.getId())
                        .sourceListingId(entity.getId())
                        .startTime(i.getStartTime())
                        .endTime(i.getEndTime())
                        .build())
                .collect(Collectors.toList());

        return PropertySourceListing.builder()
                .id(entity.getId())
                .propertyId(entity.getProperty().getId())
                .source(ListingSource.valueOf(entity.getSource().name()))
                .externalId(entity.getExternalId())
                .listingUrl(entity.getListingUrl())
                .weeklyRent(entity.getWeeklyRent())
                .bond(entity.getBond())
                .availableFrom(entity.getAvailableFrom())
                .description(entity.getDescription())
                .images(entity.getImages())
                .agentName(entity.getAgentName())
                .agencyName(entity.getAgencyName())
                .agentPhone(entity.getAgentPhone())
                .active(entity.isActive())
                .listedAt(entity.getListedAt())
                .updatedAt(entity.getUpdatedAt())
                .inspections(inspections)
                .build();
    }

    public PropertySourceListingEntity toSourceListingEntity(PropertySourceListing domain, PropertyEntity propertyEntity) {
        PropertySourceListingEntity entity = PropertySourceListingEntity.builder()
                .id(domain.getId())
                .property(propertyEntity)
                .source(PropertyEntity.ListingSourceEntity.valueOf(domain.getSource().name()))
                .externalId(domain.getExternalId())
                .listingUrl(domain.getListingUrl())
                .weeklyRent(domain.getWeeklyRent())
                .bond(domain.getBond())
                .availableFrom(domain.getAvailableFrom())
                .description(domain.getDescription())
                .images(domain.getImages())
                .agentName(domain.getAgentName())
                .agencyName(domain.getAgencyName())
                .agentPhone(domain.getAgentPhone())
                .active(domain.isActive())
                .listedAt(domain.getListedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();

        if (domain.getInspections() != null) {
            List<PropertyInspectionEntity> inspectionEntities = domain.getInspections().stream()
                    .map(i -> PropertyInspectionEntity.builder()
                            .id(i.getId())
                            .sourceListing(entity)
                            .startTime(i.getStartTime())
                            .endTime(i.getEndTime())
                            .build())
                    .collect(Collectors.toList());
            entity.setInspections(inspectionEntities);
        }

        return entity;
    }

    private Features mapFeatures(Map<String, Boolean> map) {
        if (map == null) return Features.builder().build();
        return Features.builder()
                .airConditioning(bool(map, "airConditioning"))
                .heating(bool(map, "heating"))
                .pool(bool(map, "pool"))
                .garage(bool(map, "garage"))
                .balcony(bool(map, "balcony"))
                .garden(bool(map, "garden"))
                .dishwasher(bool(map, "dishwasher"))
                .builtInWardrobes(bool(map, "builtInWardrobes"))
                .ensuite(bool(map, "ensuite"))
                .study(bool(map, "study"))
                .furnished(bool(map, "furnished"))
                .petFriendly(bool(map, "petFriendly"))
                .waterViews(bool(map, "waterViews"))
                .cityViews(bool(map, "cityViews"))
                .build();
    }

    private Map<String, Boolean> featuresToMap(Features f) {
        if (f == null) return new HashMap<>();
        Map<String, Boolean> map = new HashMap<>();
        map.put("airConditioning", f.isAirConditioning());
        map.put("heating", f.isHeating());
        map.put("pool", f.isPool());
        map.put("garage", f.isGarage());
        map.put("balcony", f.isBalcony());
        map.put("garden", f.isGarden());
        map.put("dishwasher", f.isDishwasher());
        map.put("builtInWardrobes", f.isBuiltInWardrobes());
        map.put("ensuite", f.isEnsuite());
        map.put("study", f.isStudy());
        map.put("furnished", f.isFurnished());
        map.put("petFriendly", f.isPetFriendly());
        map.put("waterViews", f.isWaterViews());
        map.put("cityViews", f.isCityViews());
        return map;
    }

    private boolean bool(Map<String, Boolean> map, String key) {
        return Boolean.TRUE.equals(map.get(key));
    }
}
