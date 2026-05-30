package com.rentalsolution.application.port.out;

import com.rentalsolution.application.port.in.SearchPropertiesUseCase;
import com.rentalsolution.domain.model.Property;

import java.util.List;
import java.util.UUID;

public interface PropertySearchPort {

    SearchPropertiesUseCase.SearchResult search(SearchPropertiesUseCase.SearchQuery query);

    void index(Property property);

    void delete(UUID propertyId);
}
