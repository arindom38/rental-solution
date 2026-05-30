package com.rentalsolution.adapter.outbound.source.domain;

import com.rentalsolution.application.port.out.PropertyIngestionPort;
import com.rentalsolution.domain.model.ListingSource;
import com.rentalsolution.domain.model.RawListing;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class DomainIngestionAdapter implements PropertyIngestionPort {

    private final DomainApiClient domainApiClient;
    private final DomainListingMapper mapper;

    @Override
    public List<RawListing> fetchRentalListings(String state, int page) {
        return domainApiClient.searchRentalListings(state, page)
                .stream()
                .flatMap(response -> mapper.toRawListing(response).stream())
                .collect(Collectors.toList());
    }

    @Override
    public ListingSource getSource() {
        return ListingSource.DOMAIN;
    }
}
