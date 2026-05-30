package com.rentalsolution.adapter.inbound.rest.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SourceLinkResponse {
    String source;
    String listingUrl;
    Integer weeklyRent;
    boolean active;
}
