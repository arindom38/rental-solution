package com.rentalsolution.application.port.in;

import com.rentalsolution.domain.model.Property;

import java.util.UUID;

public interface GetPropertyUseCase {

    Property getById(UUID id);
}
