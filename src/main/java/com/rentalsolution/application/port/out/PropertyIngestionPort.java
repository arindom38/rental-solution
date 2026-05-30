package com.rentalsolution.application.port.out;

import com.rentalsolution.domain.model.ListingSource;
import com.rentalsolution.domain.model.RawListing;

import java.util.List;

public interface PropertyIngestionPort {

    List<RawListing> fetchRentalListings(String state, int page);

    ListingSource getSource();
}
