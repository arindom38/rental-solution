package com.rentalsolution.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Address {
    String streetNumber;
    String streetName;
    String suburb;
    String postcode;
    String state;
    String displayAddress;
    Double latitude;
    Double longitude;

    public String toCanonicalKey() {
        return String.join("|",
                normalize(streetNumber),
                normalize(streetName),
                normalize(suburb),
                normalize(postcode),
                normalize(state)
        );
    }

    private String normalize(String value) {
        if (value == null) return "";
        return value.trim().toLowerCase()
                .replace("street", "st")
                .replace("road", "rd")
                .replace("avenue", "ave")
                .replace("drive", "dr")
                .replace("court", "ct")
                .replace("place", "pl")
                .replaceAll("[^a-z0-9]", "");
    }
}
