package com.rentalsolution.domain.event;

import com.rentalsolution.domain.model.ListingSource;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public class PropertyIngestedEvent {
    String externalId;
    ListingSource source;
    String rawPayload;
    LocalDateTime ingestedAt;
}
