package com.rentalsolution.application.port.in;

import com.rentalsolution.domain.model.PropertyType;
import lombok.Builder;
import lombok.Value;

public interface GetRentStatsUseCase {

    RentStats getStats(StatsQuery query);

    @Value
    @Builder
    class StatsQuery {
        String suburb;
        String postcode;
        String state;
        PropertyType propertyType;
        Integer bedrooms;
    }

    @Value
    @Builder
    class RentStats {
        Double averageWeeklyRent;
        Double medianWeeklyRent;
        Integer minWeeklyRent;
        Integer maxWeeklyRent;
        Long totalActiveListings;
        String suburb;
        String state;
        String asOf;
    }
}
