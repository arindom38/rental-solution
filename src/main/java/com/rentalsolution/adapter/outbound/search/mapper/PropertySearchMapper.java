package com.rentalsolution.adapter.outbound.search.mapper;

import com.rentalsolution.adapter.outbound.search.document.PropertyDocument;
import com.rentalsolution.domain.model.Features;
import com.rentalsolution.domain.model.Property;
import com.rentalsolution.domain.model.PropertySourceListing;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PropertySearchMapper {

    public PropertyDocument toDocument(Property property) {
        PropertySourceListing primary = getPrimaryListing(property);

        List<String> sources = Optional.ofNullable(property.getSourceListings())
                .orElse(Collections.emptyList())
                .stream()
                .filter(PropertySourceListing::isActive)
                .map(l -> l.getSource().name().toLowerCase())
                .distinct()
                .collect(Collectors.toList());

        List<String> images = primary != null && primary.getImages() != null
                ? primary.getImages().stream().limit(3).collect(Collectors.toList())
                : Collections.emptyList();

        boolean hasInspections = primary != null
                && primary.getInspections() != null
                && !primary.getInspections().isEmpty();

        GeoPoint location = null;
        if (property.getAddress().getLatitude() != null && property.getAddress().getLongitude() != null) {
            location = new GeoPoint(property.getAddress().getLatitude(), property.getAddress().getLongitude());
        }

        Features f = property.getFeatures();

        return PropertyDocument.builder()
                .id(property.getId().toString())
                .canonicalAddressKey(property.getCanonicalAddressKey())
                .displayAddress(property.getAddress().getDisplayAddress())
                .streetName(property.getAddress().getStreetName())
                .suburb(property.getAddress().getSuburb())
                .postcode(property.getAddress().getPostcode())
                .state(property.getAddress().getState())
                .location(location)
                .propertyType(property.getPropertyType() != null ? property.getPropertyType().name() : null)
                .bedrooms(property.getBedrooms())
                .bathrooms(property.getBathrooms())
                .carSpaces(property.getCarSpaces())
                .landAreaSqm(property.getLandAreaSqm())
                .internalAreaSqm(property.getInternalAreaSqm())
                .weeklyRent(primary != null ? primary.getWeeklyRent() : null)
                .bond(primary != null ? primary.getBond() : null)
                .availableFrom(primary != null && primary.getAvailableFrom() != null
                        ? primary.getAvailableFrom().toString() : null)
                .primarySource(property.getPrimarySource() != null
                        ? property.getPrimarySource().name().toLowerCase() : null)
                .listingUrl(primary != null ? primary.getListingUrl() : null)
                .images(images)
                .agencyName(primary != null ? primary.getAgencyName() : null)
                .airConditioning(f != null && f.isAirConditioning())
                .pool(f != null && f.isPool())
                .furnished(f != null && f.isFurnished())
                .petFriendly(f != null && f.isPetFriendly())
                .hasInspections(hasInspections)
                .listedAt(primary != null ? primary.getListedAt() : null)
                .updatedAt(primary != null ? primary.getUpdatedAt() : null)
                .availableOnSources(sources)
                .build();
    }

    private PropertySourceListing getPrimaryListing(Property property) {
        if (property.getSourceListings() == null || property.getSourceListings().isEmpty()) return null;
        return property.getSourceListings().stream()
                .filter(l -> l.isActive() && l.getSource() == property.getPrimarySource())
                .findFirst()
                .orElse(property.getSourceListings().get(0));
    }
}
