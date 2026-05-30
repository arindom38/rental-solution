package com.rentalsolution.adapter.inbound.rest.dto.response;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class InspectionResponse {
    LocalDateTime startTime;
    LocalDateTime endTime;
}
