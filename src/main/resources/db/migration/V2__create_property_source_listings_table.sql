CREATE TABLE property_source_listings (
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    property_id      UUID NOT NULL REFERENCES properties(id) ON DELETE CASCADE,
    source           listing_source NOT NULL,
    external_id      TEXT NOT NULL,
    listing_url      TEXT NOT NULL,
    weekly_rent      INT,
    bond             INT,
    available_from   DATE,
    description      TEXT,
    images           TEXT[] NOT NULL DEFAULT '{}',
    agent_name       TEXT,
    agency_name      TEXT,
    agent_phone      TEXT,
    is_active        BOOLEAN NOT NULL DEFAULT TRUE,
    listed_at        TIMESTAMP,
    updated_at       TIMESTAMP NOT NULL DEFAULT NOW(),
    raw_payload      JSONB,
    UNIQUE (source, external_id)
);

CREATE INDEX idx_psl_property_id  ON property_source_listings (property_id);
CREATE INDEX idx_psl_source       ON property_source_listings (source);
CREATE INDEX idx_psl_active       ON property_source_listings (is_active);
CREATE INDEX idx_psl_listed_at    ON property_source_listings (listed_at DESC);
CREATE INDEX idx_psl_weekly_rent  ON property_source_listings (weekly_rent);
CREATE INDEX idx_psl_available    ON property_source_listings (available_from);
