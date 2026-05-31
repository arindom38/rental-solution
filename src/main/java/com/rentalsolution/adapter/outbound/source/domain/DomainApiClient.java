package com.rentalsolution.adapter.outbound.source.domain;

import com.rentalsolution.adapter.outbound.source.domain.dto.DomainListingResponse;
import com.rentalsolution.adapter.outbound.source.domain.dto.DomainSearchRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DomainApiClient {

    private final WebClient webClient;
    private final DomainAuthClient authClient;

    @Value("${domain.api.base-url:https://api.domain.com.au}")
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

        log.info("Fetching Domain rental listings: state={} page={}", state, page);

        try {
            List<DomainListingResponse> results = webClient.post()
                    .uri(baseUrl + "/v1/listings/residential/_search")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + authClient.getAccessToken())
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, resp ->
                            resp.bodyToMono(String.class).map(body -> {
                                log.error("Domain API {} error: {}", resp.statusCode().value(), body);
                                return new RuntimeException("Domain API error " + resp.statusCode().value() + ": " + body);
                            })
                    )
                    .bodyToMono(new ParameterizedTypeReference<List<DomainListingResponse>>() {})
                    .block();

            return results != null ? results : List.of();

        } catch (WebClientResponseException e) {
            log.error("Domain API request failed: status={} body={}", e.getStatusCode(), e.getResponseBodyAsString());
            return List.of();
        } catch (Exception e) {
            log.error("Domain API request failed: {}", e.getMessage());
            return List.of();
        }
    }
}
