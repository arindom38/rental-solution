package com.rentalsolution.application.service;

import com.rentalsolution.application.port.in.SearchPropertiesUseCase;
import com.rentalsolution.application.port.out.CachePort;
import com.rentalsolution.application.port.out.PropertySearchPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchPropertiesService implements SearchPropertiesUseCase {

    private final PropertySearchPort propertySearchPort;
    private final CachePort cachePort;

    private static final Duration CACHE_TTL = Duration.ofMinutes(5);

    @Override
    public SearchResult search(SearchQuery query) {
        String cacheKey = buildCacheKey(query);
        return cachePort.get(cacheKey, SearchResult.class)
                .orElseGet(() -> {
                    SearchResult result = propertySearchPort.search(query);
                    cachePort.put(cacheKey, result, CACHE_TTL);
                    return result;
                });
    }

    private String buildCacheKey(SearchQuery q) {
        return String.format("search:%s:%s:%s:%s:%s:%s:%s:%s:%s:%s:%d:%d",
                q.getState(), q.getSuburb(), q.getPostcode(),
                q.getWeeklyRentMin(), q.getWeeklyRentMax(),
                q.getPropertyType(), q.getBedroomsMin(),
                q.getPetFriendly(), q.getFurnished(),
                q.getSortBy(), q.getPage(), q.getPageSize());
    }
}
