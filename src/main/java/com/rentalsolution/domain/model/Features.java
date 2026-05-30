package com.rentalsolution.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Features {
    boolean airConditioning;
    boolean heating;
    boolean pool;
    boolean garage;
    boolean balcony;
    boolean garden;
    boolean dishwasher;
    boolean builtInWardrobes;
    boolean ensuite;
    boolean study;
    boolean furnished;
    boolean petFriendly;
    boolean waterViews;
    boolean cityViews;
}
