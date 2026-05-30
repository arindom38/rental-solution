package com.rentalsolution.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;
import java.util.UUID;

@Value
@Builder
public class Inspection {
    UUID id;
    UUID sourceListingId;
    LocalDateTime startTime;
    LocalDateTime endTime;
}
