package com.rentalsolution.adapter.outbound.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "property_source_listings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertySourceListingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private PropertyEntity property;

    @Column(name = "source", nullable = false)
    @Enumerated(EnumType.STRING)
    private PropertyEntity.ListingSourceEntity source;

    @Column(name = "external_id", nullable = false)
    private String externalId;

    @Column(name = "listing_url", nullable = false)
    private String listingUrl;

    @Column(name = "weekly_rent")
    private Integer weeklyRent;

    @Column(name = "bond")
    private Integer bond;

    @Column(name = "available_from")
    private LocalDate availableFrom;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "images", columnDefinition = "TEXT[]")
    private List<String> images;

    @Column(name = "agent_name")
    private String agentName;

    @Column(name = "agency_name")
    private String agencyName;

    @Column(name = "agent_phone")
    private String agentPhone;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "listed_at")
    private LocalDateTime listedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_payload", columnDefinition = "jsonb")
    private String rawPayload;

    @OneToMany(mappedBy = "sourceListing", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PropertyInspectionEntity> inspections;
}
