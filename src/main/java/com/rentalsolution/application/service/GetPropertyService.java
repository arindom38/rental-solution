package com.rentalsolution.application.service;

import com.rentalsolution.application.port.in.GetPropertyUseCase;
import com.rentalsolution.application.port.out.PropertyRepositoryPort;
import com.rentalsolution.domain.exception.PropertyNotFoundException;
import com.rentalsolution.domain.model.Property;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetPropertyService implements GetPropertyUseCase {

    private final PropertyRepositoryPort propertyRepository;

    @Override
    public Property getById(UUID id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new PropertyNotFoundException(id));
    }
}
