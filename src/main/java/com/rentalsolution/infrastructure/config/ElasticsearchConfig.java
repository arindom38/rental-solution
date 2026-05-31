package com.rentalsolution.infrastructure.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;

@Slf4j
@Configuration
public class ElasticsearchConfig {

    @Value("${spring.data.elasticsearch.client.reactive.endpoints:localhost:9200}")
    private String elasticsearchEndpoints;

    @Bean
    public ElasticsearchClient elasticsearchClient() {
        String[] parts = elasticsearchEndpoints.split(":");
        String host = parts[0];
        int port = parts.length > 1 ? Integer.parseInt(parts[1]) : 9200;

        RestClient restClient = RestClient.builder(new HttpHost(host, port, "http")).build();
        ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
        return new ElasticsearchClient(transport);
    }

    @EventListener(ContextRefreshedEvent.class)
    public void initializeIndex() {
        try {
            ElasticsearchClient client = elasticsearchClient();
            boolean exists = client.indices().exists(e -> e.index("properties")).value();
            if (!exists) {
                client.indices().create(CreateIndexRequest.of(c -> c
                        .index("properties")
                        .settings(s -> s
                                .numberOfShards("1")
                                .numberOfReplicas("0")
                        )
                ));
                log.info("Elasticsearch index 'properties' created");
            } else {
                log.info("Elasticsearch index 'properties' already exists");
            }
        } catch (Exception e) {
            log.error("Failed to initialize Elasticsearch index: {}", e.getMessage());
        }
    }
}
