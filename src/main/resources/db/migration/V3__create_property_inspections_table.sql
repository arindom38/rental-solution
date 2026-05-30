CREATE TABLE property_inspections (
    id                UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    source_listing_id UUID NOT NULL REFERENCES property_source_listings(id) ON DELETE CASCADE,
    start_time        TIMESTAMP NOT NULL,
    end_time          TIMESTAMP NOT NULL
);

CREATE INDEX idx_inspections_listing_id  ON property_inspections (source_listing_id);
CREATE INDEX idx_inspections_start_time  ON property_inspections (start_time);
