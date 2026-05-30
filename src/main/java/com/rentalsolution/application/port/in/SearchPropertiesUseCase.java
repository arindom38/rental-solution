package com.rentalsolution.application.port.in;

import com.rentalsolution.domain.model.Property;
import com.rentalsolution.domain.model.PropertyType;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.List;

public interface SearchPropertiesUseCase {

    SearchResult search(SearchQuery query);

    @Value
    @Builder
    class SearchQuery {
        String state;
        String suburb;
        String postcode;
        Double radiusKm;
        Double centreLat;
        Double centreLng;
        Integer weeklyRentMin;
        Integer weeklyRentMax;
        PropertyType propertyType;
        Integer bedroomsMin;
        Integer bathroomsMin;
        Integer carSpacesMin;
        Boolean petFriendly;
        Boolean furnished;
        Boolean hasAirConditioning;
        Boolean hasPool;
        LocalDate availableFrom;
        Integer listedWithinDays;
        LocalDate inspectionDateFrom;
        LocalDate inspectionDateTo;
        String sortBy;
        int page;
        int pageSize;
    }

    @Value
    @Builder
    class SearchResult {
        List<Property> properties;
        long totalCount;
        int page;
        int pageSize;
    }
}
