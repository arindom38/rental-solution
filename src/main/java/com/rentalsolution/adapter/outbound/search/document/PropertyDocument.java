package com.rentalsolution.adapter.outbound.search.document;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Document(indexName = "properties")
@Setting(settingPath = "/elasticsearch/settings.json")
@Data
@Builder
public class PropertyDocument {

    @Id
    private String id;

    @Field(type = FieldType.Keyword)
    private String canonicalAddressKey;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String displayAddress;

    @Field(type = FieldType.Keyword)
    private String streetName;

    @Field(type = FieldType.Keyword)
    private String suburb;

    @Field(type = FieldType.Keyword)
    private String postcode;

    @Field(type = FieldType.Keyword)
    private String state;

    @GeoPointField
    private GeoPoint location;

    @Field(type = FieldType.Keyword)
    private String propertyType;

    @Field(type = FieldType.Integer)
    private Integer bedrooms;

    @Field(type = FieldType.Integer)
    private Integer bathrooms;

    @Field(type = FieldType.Integer)
    private Integer carSpaces;

    @Field(type = FieldType.Integer)
    private Integer landAreaSqm;

    @Field(type = FieldType.Integer)
    private Integer internalAreaSqm;

    // Denormalized from primary source listing for search performance
    @Field(type = FieldType.Integer)
    private Integer weeklyRent;

    @Field(type = FieldType.Integer)
    private Integer bond;

    @Field(type = FieldType.Date, format = DateFormat.date)
    private String availableFrom;

    @Field(type = FieldType.Keyword)
    private String primarySource;

    @Field(type = FieldType.Keyword)
    private String listingUrl;

    @Field(type = FieldType.Keyword)
    private List<String> images;

    @Field(type = FieldType.Keyword)
    private String agencyName;

    // Feature flags
    @Field(type = FieldType.Boolean)
    private Boolean airConditioning;

    @Field(type = FieldType.Boolean)
    private Boolean pool;

    @Field(type = FieldType.Boolean)
    private Boolean furnished;

    @Field(type = FieldType.Boolean)
    private Boolean petFriendly;

    @Field(type = FieldType.Boolean)
    private Boolean hasInspections;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime listedAt;

    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime updatedAt;

    // All source names this property appears on (for cross-domain display)
    @Field(type = FieldType.Keyword)
    private List<String> availableOnSources;
}
