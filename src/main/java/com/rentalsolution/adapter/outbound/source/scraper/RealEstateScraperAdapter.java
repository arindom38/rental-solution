package com.rentalsolution.adapter.outbound.source.scraper;

import com.rentalsolution.application.port.out.PropertyIngestionPort;
import com.rentalsolution.domain.model.*;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class RealEstateScraperAdapter implements PropertyIngestionPort {

    private static final String BASE_URL = "https://www.realestate.com.au";
    private static final String USER_AGENT = "Mozilla/5.0 (compatible; RentalSolutionBot/1.0)";

    @Value("${ingestion.scraper.delay-between-requests-ms:2000}")
    private long delayMs;

    @Override
    public List<RawListing> fetchRentalListings(String state, int page) {
        String url = buildSearchUrl(state, page);
        log.info("Scraping realestate.com.au: {}", url);

        try {
            Thread.sleep(delayMs);
            Document doc = Jsoup.connect(url)
                    .userAgent(USER_AGENT)
                    .timeout(15_000)
                    .get();
            return parseListings(doc);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Collections.emptyList();
        } catch (IOException e) {
            log.warn("Failed to scrape realestate.com.au page {} for state {}: {}", page, state, e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public ListingSource getSource() {
        return ListingSource.REALESTATE;
    }

    private String buildSearchUrl(String state, int page) {
        return BASE_URL + "/rent/" + state.toLowerCase() + "/?page=" + page;
    }

    private List<RawListing> parseListings(Document doc) {
        List<RawListing> results = new ArrayList<>();

        // realestate.com.au renders listing cards with data attributes on article elements
        Elements cards = doc.select("article[data-testid=listing-card-wrapper]");

        if (cards.isEmpty()) {
            // No more pages or site structure changed
            log.debug("No listing cards found — page empty or site structure changed");
            return Collections.emptyList();
        }

        for (Element card : cards) {
            try {
                RawListing listing = parseCard(card);
                if (listing != null) results.add(listing);
            } catch (Exception e) {
                log.debug("Failed to parse listing card: {}", e.getMessage());
            }
        }

        return results;
    }

    private RawListing parseCard(Element card) {
        String externalId = card.attr("data-listing-id");
        if (externalId.isBlank()) return null;

        String addressText = card.select("[data-testid=address]").text();
        String suburbText = card.select("[data-testid=address-line2]").text();

        String[] addressParts = parseAddress(addressText, suburbText);
        String streetNumber = addressParts[0];
        String streetName = addressParts[1];
        String suburb = addressParts[2];
        String postcode = addressParts[3];
        String state = addressParts[4];

        if (suburb.isBlank()) return null;

        String priceText = card.select("[data-testid=listing-card-price]").text();
        Integer weeklyRent = parseRent(priceText);

        String bedroomsText = card.select("[data-testid=property-features-text-container]").first() != null
                ? card.select("[data-testid=property-features-text-container]").first().text() : "";
        Integer bedrooms = parseFeatureCount(bedroomsText, "bed");
        Integer bathrooms = parseFeatureCount(bedroomsText, "bath");
        Integer carSpaces = parseFeatureCount(bedroomsText, "car");

        String propertyTypeText = card.select("[data-testid=listing-card-property-type]").text();

        List<String> images = new ArrayList<>();
        card.select("img[src]").stream()
                .map(img -> img.attr("src"))
                .filter(src -> src.contains("media"))
                .limit(5)
                .forEach(images::add);

        String listingUrl = BASE_URL + card.select("a[href]").attr("href");
        String agencyName = card.select("[data-testid=listing-card-agency-name]").text();

        Address address = Address.builder()
                .streetNumber(streetNumber)
                .streetName(streetName)
                .suburb(suburb)
                .postcode(postcode)
                .state(state)
                .displayAddress(addressText + ", " + suburbText)
                .build();

        return RawListing.builder()
                .address(address)
                .propertyType(mapPropertyType(propertyTypeText))
                .bedrooms(bedrooms)
                .bathrooms(bathrooms)
                .carSpaces(carSpaces)
                .features(Features.builder().build())
                .source(ListingSource.REALESTATE)
                .externalId(externalId)
                .listingUrl(listingUrl)
                .weeklyRent(weeklyRent)
                .images(images)
                .agencyName(agencyName)
                .listedAt(LocalDateTime.now())
                .inspections(Collections.emptyList())
                .build();
    }

    private String[] parseAddress(String addressLine1, String addressLine2) {
        // addressLine2 format: "Suburb STATE POSTCODE"
        String streetNumber = "";
        String streetName = addressLine1;
        String suburb = "";
        String postcode = "";
        String state = "";

        if (!addressLine1.isBlank()) {
            String[] parts = addressLine1.split(" ", 2);
            if (parts[0].matches("\\d+[A-Za-z]?")) {
                streetNumber = parts[0];
                streetName = parts.length > 1 ? parts[1] : "";
            }
        }

        if (!addressLine2.isBlank()) {
            String[] parts = addressLine2.split(" ");
            if (parts.length >= 3) {
                postcode = parts[parts.length - 1];
                state = parts[parts.length - 2];
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < parts.length - 2; i++) {
                    if (i > 0) sb.append(" ");
                    sb.append(parts[i]);
                }
                suburb = sb.toString();
            } else if (parts.length == 1) {
                suburb = addressLine2;
            }
        }

        return new String[]{streetNumber, streetName, suburb, postcode, state};
    }

    private Integer parseRent(String priceText) {
        if (priceText == null || priceText.isBlank()) return null;
        String digits = priceText.replaceAll("[^0-9]", "");
        if (digits.isBlank()) return null;
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseFeatureCount(String text, String feature) {
        if (text == null || text.isBlank()) return null;
        String[] parts = text.toLowerCase().split("\\s+");
        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i + 1].startsWith(feature)) {
                try {
                    return Integer.parseInt(parts[i]);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
        }
        return null;
    }

    private PropertyType mapPropertyType(String type) {
        if (type == null) return PropertyType.OTHER;
        return switch (type.toLowerCase().trim()) {
            case "house" -> PropertyType.HOUSE;
            case "apartment" -> PropertyType.APARTMENT;
            case "unit" -> PropertyType.UNIT;
            case "townhouse" -> PropertyType.TOWNHOUSE;
            case "villa" -> PropertyType.VILLA;
            case "studio" -> PropertyType.STUDIO;
            default -> PropertyType.OTHER;
        };
    }
}
