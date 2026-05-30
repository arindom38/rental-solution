package com.rentalsolution.adapter.outbound.persistence.repository;

import com.rentalsolution.adapter.outbound.persistence.entity.PropertyEntity;
import com.rentalsolution.adapter.outbound.persistence.entity.PropertySourceListingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertySourceListingJpaRepository extends JpaRepository<PropertySourceListingEntity, UUID> {

    Optional<PropertySourceListingEntity> findBySourceAndExternalId(
            PropertyEntity.ListingSourceEntity source,
            String externalId
    );

    List<PropertySourceListingEntity> findByPropertyIdAndActiveTrue(UUID propertyId);
}
