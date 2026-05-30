package com.rentalsolution.infrastructure.scheduler;

import com.rentalsolution.adapter.outbound.source.domain.DomainIngestionAdapter;
import com.rentalsolution.adapter.outbound.source.scraper.RealEstateScraperAdapter;
import com.rentalsolution.application.service.PropertyIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class IngestionScheduler {

    private final PropertyIngestionService ingestionService;
    private final DomainIngestionAdapter domainIngestionAdapter;
    private final RealEstateScraperAdapter realEstateScraperAdapter;

    @Value("${ingestion.domain.enabled:true}")
    private boolean domainEnabled;

    @Value("${ingestion.scraper.enabled:true}")
    private boolean scraperEnabled;

    @Value("${ingestion.domain.states:NSW,VIC,QLD,WA,SA,TAS,ACT,NT}")
    private List<String> states;

    @Scheduled(cron = "${ingestion.domain.cron:0 0 */2 * * *}")
    public void runDomainIngestion() {
        if (!domainEnabled) {
            log.info("Domain ingestion disabled, skipping");
            return;
        }
        log.info("Starting scheduled Domain API ingestion for {} states", states.size());
        for (String state : states) {
            try {
                ingestionService.ingest(domainIngestionAdapter, state);
            } catch (Exception e) {
                log.error("Domain ingestion failed for state {}: {}", state, e.getMessage());
            }
        }
    }

    @Scheduled(cron = "${ingestion.scraper.cron:0 30 */3 * * *}")
    public void runScraperIngestion() {
        if (!scraperEnabled) {
            log.info("Scraper ingestion disabled, skipping");
            return;
        }
        log.info("Starting scheduled scraper ingestion for {} states", states.size());
        for (String state : states) {
            try {
                ingestionService.ingest(realEstateScraperAdapter, state);
            } catch (Exception e) {
                log.error("Scraper ingestion failed for state {}: {}", state, e.getMessage());
            }
        }
    }
}
