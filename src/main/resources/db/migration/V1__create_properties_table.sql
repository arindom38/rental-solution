CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE properties (
    id                    UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    canonical_address_key TEXT NOT NULL UNIQUE,
    street_number         TEXT,
    street_name           TEXT NOT NULL,
    suburb                TEXT NOT NULL,
    postcode              TEXT NOT NULL,
    state                 VARCHAR(3) NOT NULL,
    display_address       TEXT,
    geo_lat               DOUBLE PRECISION,
    geo_lng               DOUBLE PRECISION,
    property_type         VARCHAR(20),
    bedrooms              INT,
    bathrooms             INT,
    car_spaces            INT,
    land_area_sqm         INT,
    internal_area_sqm     INT,
    features              JSONB NOT NULL DEFAULT '{}',
    primary_source        VARCHAR(20) NOT NULL,
    created_at            TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_properties_suburb_state ON properties (suburb, state);
CREATE INDEX idx_properties_postcode      ON properties (postcode);
CREATE INDEX idx_properties_state         ON properties (state);
CREATE INDEX idx_properties_geo           ON properties (geo_lat, geo_lng);
