package com.rentalsolution.adapter.outbound.source.domain;

import com.rentalsolution.adapter.outbound.source.domain.dto.DomainListingResponse;
import com.rentalsolution.adapter.outbound.source.domain.dto.DomainSearchRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DomainApiClient {

    private final WebClient webClient;
    private final DomainAuthClient authClient;

    @Value("${domain.api.base-url}")
    private String baseUrl;

    @Value("${domain.api.page-size:20}")
    private int pageSize;

    public List<DomainListingResponse> searchRentalListings(String state, int page) {
        DomainSearchRequest request = DomainSearchRequest.builder()
                .listingType("Rent")
                .locations(List.of(
                        DomainSearchRequest.LocationFilter.builder()
                                .state(state)
                                .includeSurroundingSuburbs(false)
                                .build()
                ))
                .pageNumber(page)
                .pageSize(pageSize)
                .sort(DomainSearchRequest.Sort.builder()
                        .sortKey("DateUpdated")
                        .direction("Descending")
                        .build())
                .build();

        log.debug("Fetching Domain rental listings for state={} page={}", state, page);

        List<DomainListingResponse> results = webClient.post()
                .uri(baseUrl + "/v1/listings/residential/_search")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + authClient.getAccessToken())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<DomainListingResponse>>() {})
                .block();

        return results != null ? results : List.of();
    }
}
