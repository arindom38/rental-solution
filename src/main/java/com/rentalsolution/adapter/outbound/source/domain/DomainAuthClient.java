package com.rentalsolution.adapter.outbound.source.domain;

import com.rentalsolution.adapter.outbound.source.domain.dto.DomainTokenResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
@RequiredArgsConstructor
public class DomainAuthClient {

    private final WebClient webClient;

    @Value("${domain.api.client-id:}")
    private String clientId;

    @Value("${domain.api.client-secret:}")
    private String clientSecret;

    @Value("${domain.api.auth-url:https://auth.domain.com.au/v1/connect/token}")
    private String authUrl;

    private final AtomicReference<String> cachedToken = new AtomicReference<>();
    private volatile Instant tokenExpiry = Instant.MIN;

    public String getAccessToken() {
        if (cachedToken.get() != null && Instant.now().isBefore(tokenExpiry)) {
            return cachedToken.get();
        }
        return refreshToken();
    }

    private synchronized String refreshToken() {
        if (cachedToken.get() != null && Instant.now().isBefore(tokenExpiry)) {
            return cachedToken.get();
        }
        if (clientId == null || clientId.isBlank() || clientSecret == null || clientSecret.isBlank()) {
            throw new IllegalStateException("Domain API credentials not configured. Set DOMAIN_CLIENT_ID and DOMAIN_CLIENT_SECRET in your .env file.");
        }

        log.info("Refreshing Domain API access token");

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("scope", "api_listings_read");

        DomainTokenResponse response = webClient.post()
                .uri(authUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(form))
                .retrieve()
                .bodyToMono(DomainTokenResponse.class)
                .block();

        if (response == null || response.getAccessToken() == null) {
            throw new IllegalStateException("Failed to obtain Domain API access token");
        }

        cachedToken.set(response.getAccessToken());
        tokenExpiry = Instant.now().plusSeconds(response.getExpiresIn() - 60);
        return response.getAccessToken();
    }
}
