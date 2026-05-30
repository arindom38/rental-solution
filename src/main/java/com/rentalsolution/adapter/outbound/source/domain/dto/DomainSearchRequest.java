package com.rentalsolution.adapter.outbound.source.domain.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DomainSearchRequest {

    private String listingType;
    private List<String> propertyTypes;
    private List<LocationFilter> locations;
    private Integer minBedrooms;
    private Integer maxBedrooms;
    private Integer minBathrooms;
    private Integer minCarspaces;
    private Integer minPrice;
    private Integer maxPrice;
    private String furnishedFilter;
    private String petsAllowedFilter;
    private Integer pageNumber;
    private Integer pageSize;
    private Sort sort;

    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class LocationFilter {
        private String state;
        private String suburb;
        private String postCode;
        private Boolean includeSurroundingSuburbs;
    }

    @Data
    @Builder
    public static class Sort {
        private String sortKey;
        private String direction;
    }
}
