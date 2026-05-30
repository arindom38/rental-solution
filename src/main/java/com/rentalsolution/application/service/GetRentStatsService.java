package com.rentalsolution.application.service;

import com.rentalsolution.application.port.in.GetRentStatsUseCase;
import com.rentalsolution.application.port.out.PropertyRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GetRentStatsService implements GetRentStatsUseCase {

    private final PropertyRepositoryPort propertyRepository;

    @Override
    public RentStats getStats(StatsQuery query) {
        String propertyType = query.getPropertyType() != null ? query.getPropertyType().name() : null;
        PropertyRepositoryPort.RentStatsResult result = propertyRepository.computeRentStats(
                query.getSuburb(),
                query.getPostcode(),
                query.getState(),
                propertyType,
                query.getBedrooms()
        );

        return RentStats.builder()
                .averageWeeklyRent(result.average())
                .medianWeeklyRent(result.median())
                .minWeeklyRent(result.min())
                .maxWeeklyRent(result.max())
                .totalActiveListings(result.count())
                .suburb(query.getSuburb())
                .state(query.getState())
                .asOf(LocalDate.now().toString())
                .build();
    }
}
