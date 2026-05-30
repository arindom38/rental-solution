package com.rentalsolution.adapter.inbound.rest;

import com.rentalsolution.adapter.inbound.rest.dto.request.PropertySearchRequest;
import com.rentalsolution.adapter.inbound.rest.dto.response.*;
import com.rentalsolution.application.port.in.GetPropertyUseCase;
import com.rentalsolution.application.port.in.SearchPropertiesUseCase;
import com.rentalsolution.domain.model.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final SearchPropertiesUseCase searchPropertiesUseCase;
    private final GetPropertyUseCase getPropertyUseCase;

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<PropertySummaryResponse>> search(@Valid PropertySearchRequest request) {
        SearchPropertiesUseCase.SearchQuery query = toQuery(request);
        SearchPropertiesUseCase.SearchResult result = searchPropertiesUseCase.search(query);

        List<PropertySummaryResponse> data = result.getProperties()
                .stream()
                .map(this::toSummaryResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(PagedResponse.of(data, result.getTotalCount(), result.getPage(), result.getPageSize()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyDetailResponse> getById(@PathVariable UUID id) {
        Property property = getPropertyUseCase.getById(id);
        return ResponseEntity.ok(toDetailResponse(property));
    }

    private SearchPropertiesUseCase.SearchQuery toQuery(PropertySearchRequest req) {
        PropertyType propertyType = null;
        if (req.getPropertyType() != null) {
            try {
                propertyType = PropertyType.valueOf(req.getPropertyType().toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        return SearchPropertiesUseCase.SearchQuery.builder()
                .state(req.getState())
                .suburb(req.getSuburb())
                .postcode(req.getPostcode())
                .radiusKm(req.getRadiusKm())
                .weeklyRentMin(req.getWeeklyRentMin())
                .weeklyRentMax(req.getWeeklyRentMax())
                .propertyType(propertyType)
                .bedroomsMin(req.getBedroomsMin())
                .bathroomsMin(req.getBathroomsMin())
                .carSpacesMin(req.getCarSpacesMin())
                .petFriendly(req.getPetFriendly())
                .furnished(req.getFurnished())
                .hasAirConditioning(req.getHasAirConditioning())
                .hasPool(req.getHasPool())
                .availableFrom(req.getAvailableFrom())
                .listedWithinDays(req.getListedWithinDays())
                .inspectionDateFrom(req.getInspectionDateFrom())
                .inspectionDateTo(req.getInspectionDateTo())
                .sortBy(req.getSortBy())
                .page(req.getPage())
                .pageSize(req.getPageSize())
                .build();
    }

    private PropertySummaryResponse toSummaryResponse(Property property) {
        PropertySourceListing primary = getPrimaryListing(property);
        List<String> images = primary != null && primary.getImages() != null
                ? primary.getImages().stream().limit(3).collect(Collectors.toList())
                : Collections.emptyList();
        List<String> sources = property.getSourceListings() != null
                ? property.getSourceListings().stream().filter(PropertySourceListing::isActive)
                    .map(l -> l.getSource().name().toLowerCase()).distinct().collect(Collectors.toList())
                : Collections.emptyList();

        Features f = property.getFeatures();

        return PropertySummaryResponse.builder()
                .id(property.getId().toString())
                .displayAddress(property.getAddress().getDisplayAddress())
                .suburb(property.getAddress().getSuburb())
                .postcode(property.getAddress().getPostcode())
                .state(property.getAddress().getState())
                .propertyType(property.getPropertyType() != null ? property.getPropertyType().name() : null)
                .bedrooms(property.getBedrooms())
                .bathrooms(property.getBathrooms())
                .carSpaces(property.getCarSpaces())
                .weeklyRent(primary != null ? primary.getWeeklyRent() : null)
                .bond(primary != null ? primary.getBond() : null)
                .availableFrom(primary != null && primary.getAvailableFrom() != null
                        ? primary.getAvailableFrom().toString() : null)
                .primarySource(property.getPrimarySource() != null
                        ? property.getPrimarySource().name().toLowerCase() : null)
                .listingUrl(primary != null ? primary.getListingUrl() : null)
                .images(images)
                .agencyName(primary != null ? primary.getAgencyName() : null)
                .petFriendly(f != null && f.isPetFriendly())
                .furnished(f != null && f.isFurnished())
                .availableOnSources(sources)
                .listedAt(primary != null && primary.getListedAt() != null
                        ? primary.getListedAt().toString() : null)
                .build();
    }

    private PropertyDetailResponse toDetailResponse(Property property) {
        PropertySourceListing primary = getPrimaryListing(property);
        Features f = property.getFeatures();
        Address addr = property.getAddress();

        List<SourceLinkResponse> sourceLinks = property.getSourceListings() != null
                ? property.getSourceListings().stream().map(l -> SourceLinkResponse.builder()
                        .source(l.getSource().name().toLowerCase())
                        .listingUrl(l.getListingUrl())
                        .weeklyRent(l.getWeeklyRent())
                        .active(l.isActive())
                        .build()).collect(Collectors.toList())
                : Collections.emptyList();

        List<String> images = primary != null && primary.getImages() != null
                ? primary.getImages().stream().limit(3).collect(Collectors.toList())
                : Collections.emptyList();

        List<InspectionResponse> inspections = primary != null && primary.getInspections() != null
                ? primary.getInspections().stream()
                    .map(i -> InspectionResponse.builder()
                            .startTime(i.getStartTime())
                            .endTime(i.getEndTime())
                            .build())
                    .collect(Collectors.toList())
                : Collections.emptyList();

        return PropertyDetailResponse.builder()
                .id(property.getId().toString())
                .address(PropertyDetailResponse.AddressResponse.builder()
                        .streetNumber(addr.getStreetNumber())
                        .streetName(addr.getStreetName())
                        .suburb(addr.getSuburb())
                        .postcode(addr.getPostcode())
                        .state(addr.getState())
                        .displayAddress(addr.getDisplayAddress())
                        .latitude(addr.getLatitude())
                        .longitude(addr.getLongitude())
                        .build())
                .propertyType(property.getPropertyType() != null ? property.getPropertyType().name() : null)
                .bedrooms(property.getBedrooms())
                .bathrooms(property.getBathrooms())
                .carSpaces(property.getCarSpaces())
                .landAreaSqm(property.getLandAreaSqm())
                .internalAreaSqm(property.getInternalAreaSqm())
                .features(f != null ? PropertyDetailResponse.FeaturesResponse.builder()
                        .airConditioning(f.isAirConditioning())
                        .heating(f.isHeating())
                        .pool(f.isPool())
                        .garage(f.isGarage())
                        .balcony(f.isBalcony())
                        .garden(f.isGarden())
                        .dishwasher(f.isDishwasher())
                        .builtInWardrobes(f.isBuiltInWardrobes())
                        .ensuite(f.isEnsuite())
                        .study(f.isStudy())
                        .furnished(f.isFurnished())
                        .petFriendly(f.isPetFriendly())
                        .waterViews(f.isWaterViews())
                        .cityViews(f.isCityViews())
                        .build() : null)
                .primaryListing(primary != null ? PropertyDetailResponse.PrimaryListingResponse.builder()
                        .source(primary.getSource().name().toLowerCase())
                        .listingUrl(primary.getListingUrl())
                        .weeklyRent(primary.getWeeklyRent())
                        .bond(primary.getBond())
                        .availableFrom(primary.getAvailableFrom() != null ? primary.getAvailableFrom().toString() : null)
                        .agentName(primary.getAgentName())
                        .agencyName(primary.getAgencyName())
                        .agentPhone(primary.getAgentPhone())
                        .images(images)
                        .description(primary.getDescription())
                        .inspections(inspections)
                        .listedAt(primary.getListedAt() != null ? primary.getListedAt().toString() : null)
                        .build() : null)
                .availableOn(sourceLinks)
                .build();
    }

    private PropertySourceListing getPrimaryListing(Property property) {
        if (property.getSourceListings() == null || property.getSourceListings().isEmpty()) return null;
        return property.getSourceListings().stream()
                .filter(l -> l.isActive() && l.getSource() == property.getPrimarySource())
                .findFirst()
                .orElse(property.getSourceListings().get(0));
    }
}
