package com.rentalsolution.adapter.outbound.source.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DomainListingResponse {

    private String type;
    private Listing listing;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Listing {
        private Long id;
        private String status;
        private String listingType;
        private PropertyDetails propertyDetails;
        private PriceDetails priceDetails;
        private List<Media> media;
        private List<InspectionTime> inspectionDetails;
        private Advertiser advertiser;
        private String headline;
        private String summaryDescription;
        private String dateAvailable;
        private String datePosted;
        private String dateUpdated;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PropertyDetails {
        private String propertyType;
        private Integer bathrooms;
        private Integer bedrooms;
        private Integer carspaces;
        private Integer landArea;
        private Integer buildingArea;
        private String displayableAddress;
        private String suburb;
        private String state;
        private String postCode;
        private Double latitude;
        private Double longitude;
        private String streetNumber;
        private String street;
        private List<String> features;
        private Boolean isRural;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PriceDetails {
        private String displayPrice;
        private Integer price;
        private Integer bond;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Media {
        private String category;
        private String url;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class InspectionTime {
        private String openedTime;
        private String closedTime;
        private Boolean recurrence;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Advertiser {
        private String type;
        private String name;
        private String id;
        private Contact contact;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Contact {
        private String name;
        private String phone;
    }
}
