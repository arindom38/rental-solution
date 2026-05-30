package com.rentalsolution.adapter.outbound.persistence.repository;

import com.rentalsolution.adapter.outbound.persistence.entity.PropertyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PropertyJpaRepository extends JpaRepository<PropertyEntity, UUID> {

    Optional<PropertyEntity> findByCanonicalAddressKey(String canonicalAddressKey);

    @Query(value = """
            SELECT
                AVG(psl.weekly_rent)                                     AS average,
                PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY psl.weekly_rent) AS median,
                MIN(psl.weekly_rent)                                     AS min,
                MAX(psl.weekly_rent)                                     AS max,
                COUNT(*)                                                  AS count
            FROM property_source_listings psl
            JOIN properties p ON p.id = psl.property_id
            WHERE psl.is_active = true
              AND psl.weekly_rent IS NOT NULL
              AND (:suburb IS NULL OR LOWER(p.suburb) = LOWER(:suburb))
              AND (:postcode IS NULL OR p.postcode = :postcode)
              AND (:state IS NULL OR p.state = :state)
              AND (:propertyType IS NULL OR p.property_type = CAST(:propertyType AS property_type))
              AND (:bedrooms IS NULL OR p.bedrooms = :bedrooms)
            """, nativeQuery = true)
    RentStatsProjection computeRentStats(
            @Param("suburb") String suburb,
            @Param("postcode") String postcode,
            @Param("state") String state,
            @Param("propertyType") String propertyType,
            @Param("bedrooms") Integer bedrooms
    );

    interface RentStatsProjection {
        Double getAverage();
        Double getMedian();
        Integer getMin();
        Integer getMax();
        Long getCount();
    }
}
