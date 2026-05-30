package com.rentalsolution.adapter.inbound.rest.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class PropertySearchRequest {

    private String state;
    private String suburb;
    private String postcode;

    @Min(0) @Max(100)
    private Double radiusKm;

    @Min(0)
    private Integer weeklyRentMin;

    @Min(0)
    private Integer weeklyRentMax;

    private String propertyType;

    @Min(0) @Max(10)
    private Integer bedroomsMin;

    @Min(0) @Max(10)
    private Integer bathroomsMin;

    @Min(0) @Max(10)
    private Integer carSpacesMin;

    private Boolean petFriendly;
    private Boolean furnished;
    private Boolean hasAirConditioning;
    private Boolean hasPool;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate availableFrom;

    private Integer listedWithinDays;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate inspectionDateFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate inspectionDateTo;

    private String sortBy;

    @Min(0)
    private int page = 0;

    @Min(1) @Max(50)
    private int pageSize = 20;
}
