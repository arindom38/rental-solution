package com.rentalsolution.adapter.outbound.persistence;

import com.rentalsolution.adapter.outbound.persistence.entity.PropertyEntity;
import com.rentalsolution.adapter.outbound.persistence.mapper.PropertyPersistenceMapper;
import com.rentalsolution.adapter.outbound.persistence.repository.PropertyJpaRepository;
import com.rentalsolution.adapter.outbound.persistence.repository.PropertySourceListingJpaRepository;
import com.rentalsolution.application.port.out.PropertyRepositoryPort;
import com.rentalsolution.domain.model.Property;
import com.rentalsolution.domain.model.PropertySourceListing;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PropertyPersistenceAdapter implements PropertyRepositoryPort {

    private final PropertyJpaRepository propertyRepo;
    private final PropertySourceListingJpaRepository listingRepo;
    private final PropertyPersistenceMapper mapper;

    @Override
    public Optional<Property> findById(UUID id) {
        return propertyRepo.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Property> findByCanonicalKey(String canonicalKey) {
        return propertyRepo.findByCanonicalAddressKey(canonicalKey).map(mapper::toDomain);
    }

    @Override
    public Property save(Property property) {
        PropertyEntity entity = mapper.toEntity(property);
        return mapper.toDomain(propertyRepo.save(entity));
    }

    @Override
    public PropertySourceListing saveSourceListing(PropertySourceListing listing) {
        PropertyEntity propertyRef = propertyRepo.getReferenceById(listing.getPropertyId());
        var entity = mapper.toSourceListingEntity(listing, propertyRef);
        return mapper.toSourceListingDomain(listingRepo.save(entity));
    }

    @Override
    public Optional<PropertySourceListing> findSourceListing(String source, String externalId) {
        PropertyEntity.ListingSourceEntity sourceEntity = PropertyEntity.ListingSourceEntity.valueOf(source);
        return listingRepo.findBySourceAndExternalId(sourceEntity, externalId)
                .map(mapper::toSourceListingDomain);
    }

    @Override
    public List<PropertySourceListing> findActiveListingsByPropertyId(UUID propertyId) {
        return listingRepo.findByPropertyIdAndActiveTrue(propertyId)
                .stream()
                .map(mapper::toSourceListingDomain)
                .collect(Collectors.toList());
    }

    @Override
    public RentStatsResult computeRentStats(String suburb, String postcode, String state, String propertyType, Integer bedrooms) {
        PropertyJpaRepository.RentStatsProjection projection =
                propertyRepo.computeRentStats(suburb, postcode, state, propertyType, bedrooms);
        return new RentStatsResult(
                projection.getAverage(),
                projection.getMedian(),
                projection.getMin(),
                projection.getMax(),
                projection.getCount()
        );
    }
}
