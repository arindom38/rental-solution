package com.rentalsolution.adapter.outbound.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "properties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "canonical_address_key", nullable = false, unique = true)
    private String canonicalAddressKey;

    @Column(name = "street_number")
    private String streetNumber;

    @Column(name = "street_name", nullable = false)
    private String streetName;

    @Column(name = "suburb", nullable = false)
    private String suburb;

    @Column(name = "postcode", nullable = false)
    private String postcode;

    @Column(name = "state", nullable = false, length = 3)
    private String state;

    @Column(name = "display_address")
    private String displayAddress;

    @Column(name = "geo_lat")
    private Double geoLat;

    @Column(name = "geo_lng")
    private Double geoLng;

    @Column(name = "property_type")
    @Enumerated(EnumType.STRING)
    private PropertyTypeEntity propertyType;

    @Column(name = "bedrooms")
    private Integer bedrooms;

    @Column(name = "bathrooms")
    private Integer bathrooms;

    @Column(name = "car_spaces")
    private Integer carSpaces;

    @Column(name = "land_area_sqm")
    private Integer landAreaSqm;

    @Column(name = "internal_area_sqm")
    private Integer internalAreaSqm;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "features", columnDefinition = "jsonb")
    private Map<String, Boolean> features;

    @Column(name = "primary_source", nullable = false)
    @Enumerated(EnumType.STRING)
    private ListingSourceEntity primarySource;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "property", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<PropertySourceListingEntity> sourceListings;

    public enum PropertyTypeEntity {
        HOUSE, APARTMENT, UNIT, TOWNHOUSE, VILLA, STUDIO, DUPLEX, TERRACE, OTHER
    }

    public enum ListingSourceEntity {
        DOMAIN, REALESTATE, HOMELY
    }
}
