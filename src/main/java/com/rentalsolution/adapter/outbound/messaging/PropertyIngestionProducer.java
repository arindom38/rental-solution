package com.rentalsolution.adapter.outbound.messaging;

import com.rentalsolution.domain.event.PropertyIngestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PropertyIngestionProducer {

    static final String TOPIC = "property.ingested";

    private final KafkaTemplate<String, PropertyIngestedEvent> kafkaTemplate;

    public void publish(PropertyIngestedEvent event) {
        kafkaTemplate.send(TOPIC, event.getExternalId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish ingestion event for {}: {}", event.getExternalId(), ex.getMessage());
                    } else {
                        log.debug("Published ingestion event: {}", event.getExternalId());
                    }
                });
    }
}
