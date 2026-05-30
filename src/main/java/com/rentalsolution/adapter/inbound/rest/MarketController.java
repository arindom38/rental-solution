package com.rentalsolution.adapter.inbound.rest;

import com.rentalsolution.application.port.in.GetRentStatsUseCase;
import com.rentalsolution.domain.model.PropertyType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/market")
@RequiredArgsConstructor
public class MarketController {

    private final GetRentStatsUseCase getRentStatsUseCase;

    @GetMapping("/rent-stats")
    public ResponseEntity<GetRentStatsUseCase.RentStats> getRentStats(
            @RequestParam(required = false) String suburb,
            @RequestParam(required = false) String postcode,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) Integer bedrooms) {

        PropertyType type = null;
        if (propertyType != null) {
            try {
                type = PropertyType.valueOf(propertyType.toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        GetRentStatsUseCase.StatsQuery query = GetRentStatsUseCase.StatsQuery.builder()
                .suburb(suburb)
                .postcode(postcode)
                .state(state)
                .propertyType(type)
                .bedrooms(bedrooms)
                .build();

        return ResponseEntity.ok(getRentStatsUseCase.getStats(query));
    }
}
