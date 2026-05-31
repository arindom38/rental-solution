package com.rentalsolution.adapter.outbound.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.rentalsolution.adapter.outbound.persistence.PropertyPersistenceAdapter;
import com.rentalsolution.adapter.outbound.search.document.PropertyDocument;
import com.rentalsolution.adapter.outbound.search.mapper.PropertySearchMapper;
import com.rentalsolution.application.port.in.SearchPropertiesUseCase;
import com.rentalsolution.application.port.out.PropertySearchPort;
import com.rentalsolution.domain.model.Property;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class PropertySearchAdapter implements PropertySearchPort {

    private final ElasticsearchClient esClient;
    private final PropertySearchMapper searchMapper;
    private final PropertyPersistenceAdapter persistenceAdapter;

    @Override
    public SearchPropertiesUseCase.SearchResult search(SearchPropertiesUseCase.SearchQuery query) {
        try {
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();

            if (query.getState() != null) {
                boolQuery.filter(f -> f.term(t -> t.field("state").value(query.getState())));
            }
            if (query.getSuburb() != null) {
                boolQuery.filter(f -> f.term(t -> t.field("suburb").value(query.getSuburb())));
            }
            if (query.getPostcode() != null) {
                boolQuery.filter(f -> f.term(t -> t.field("postcode").value(query.getPostcode())));
            }
            if (query.getPropertyType() != null) {
                boolQuery.filter(f -> f.term(t -> t.field("propertyType").value(query.getPropertyType().name())));
            }
            if (query.getWeeklyRentMin() != null || query.getWeeklyRentMax() != null) {
                boolQuery.filter(f -> f.range(r -> {
                    r.field("weeklyRent");
                    if (query.getWeeklyRentMin() != null) r.gte(co.elastic.clients.json.JsonData.of(query.getWeeklyRentMin()));
                    if (query.getWeeklyRentMax() != null) r.lte(co.elastic.clients.json.JsonData.of(query.getWeeklyRentMax()));
                    return r;
                }));
            }
            if (query.getBedroomsMin() != null) {
                boolQuery.filter(f -> f.range(r -> r.field("bedrooms").gte(co.elastic.clients.json.JsonData.of(query.getBedroomsMin()))));
            }
            if (query.getBathroomsMin() != null) {
                boolQuery.filter(f -> f.range(r -> r.field("bathrooms").gte(co.elastic.clients.json.JsonData.of(query.getBathroomsMin()))));
            }
            if (query.getCarSpacesMin() != null) {
                boolQuery.filter(f -> f.range(r -> r.field("carSpaces").gte(co.elastic.clients.json.JsonData.of(query.getCarSpacesMin()))));
            }
            if (Boolean.TRUE.equals(query.getPetFriendly())) {
                boolQuery.filter(f -> f.term(t -> t.field("petFriendly").value(true)));
            }
            if (Boolean.TRUE.equals(query.getFurnished())) {
                boolQuery.filter(f -> f.term(t -> t.field("furnished").value(true)));
            }
            if (Boolean.TRUE.equals(query.getHasAirConditioning())) {
                boolQuery.filter(f -> f.term(t -> t.field("airConditioning").value(true)));
            }
            if (Boolean.TRUE.equals(query.getHasPool())) {
                boolQuery.filter(f -> f.term(t -> t.field("pool").value(true)));
            }
            if (query.getAvailableFrom() != null) {
                boolQuery.filter(f -> f.range(r -> r.field("availableFrom")
                        .lte(co.elastic.clients.json.JsonData.of(query.getAvailableFrom().toString()))));
            }
            if (query.getListedWithinDays() != null) {
                String since = java.time.LocalDateTime.now()
                        .minusDays(query.getListedWithinDays()).toString();
                boolQuery.filter(f -> f.range(r -> r.field("listedAt").gte(co.elastic.clients.json.JsonData.of(since))));
            }
            if (query.getInspectionDateFrom() != null) {
                boolQuery.filter(f -> f.term(t -> t.field("hasInspections").value(true)));
            }

            int from = query.getPage() * query.getPageSize();

            SearchRequest.Builder searchRequest = new SearchRequest.Builder()
                    .index("properties")
                    .query(q -> q.bool(boolQuery.build()))
                    .from(from)
                    .size(query.getPageSize());

            applySorting(searchRequest, query.getSortBy());

            SearchResponse<PropertyDocument> response = esClient.search(searchRequest.build(), PropertyDocument.class);

            List<Property> properties = response.hits().hits().stream()
                    .map(Hit::source)
                    .filter(doc -> doc != null)
                    .map(doc -> persistenceAdapter.findById(UUID.fromString(doc.getId())).orElse(null))
                    .filter(p -> p != null)
                    .collect(Collectors.toList());

            long total = response.hits().total() != null ? response.hits().total().value() : 0;

            return SearchPropertiesUseCase.SearchResult.builder()
                    .properties(properties)
                    .totalCount(total)
                    .page(query.getPage())
                    .pageSize(query.getPageSize())
                    .build();

        } catch (co.elastic.clients.elasticsearch._types.ElasticsearchException e) {
            if ("index_not_found_exception".equals(e.error().type())) {
                log.warn("Elasticsearch index 'properties' not found — no data ingested yet");
            } else {
                log.error("Elasticsearch error during search: {}", e.getMessage());
            }
            return emptyResult(query);
        } catch (IOException e) {
            log.error("Elasticsearch search failed: {}", e.getMessage());
            return emptyResult(query);
        }
    }

    @Override
    public void index(Property property) {
        PropertyDocument doc = searchMapper.toDocument(property);
        try {
            esClient.index(i -> i.index("properties").id(property.getId().toString()).document(doc));
        } catch (IOException e) {
            log.error("Failed to index property {}: {}", property.getId(), e.getMessage());
        }
    }

    @Override
    public void delete(UUID propertyId) {
        try {
            esClient.delete(d -> d.index("properties").id(propertyId.toString()));
        } catch (IOException e) {
            log.error("Failed to delete property {} from index: {}", propertyId, e.getMessage());
        }
    }

    private SearchPropertiesUseCase.SearchResult emptyResult(SearchPropertiesUseCase.SearchQuery query) {
        return SearchPropertiesUseCase.SearchResult.builder()
                .properties(List.of())
                .totalCount(0)
                .page(query.getPage())
                .pageSize(query.getPageSize())
                .build();
    }

    private void applySorting(SearchRequest.Builder request, String sortBy) {
        if (sortBy == null) return;
        switch (sortBy) {
            case "weekly_rent_asc"    -> request.sort(s -> s.field(f -> f.field("weeklyRent").order(SortOrder.Asc)));
            case "weekly_rent_desc"   -> request.sort(s -> s.field(f -> f.field("weeklyRent").order(SortOrder.Desc)));
            case "date_listed_desc"   -> request.sort(s -> s.field(f -> f.field("listedAt").order(SortOrder.Desc)));
            case "bedrooms_desc"      -> request.sort(s -> s.field(f -> f.field("bedrooms").order(SortOrder.Desc)));
        }
    }
}
