package com.notepersona.config;

import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/**
 * The HTTP client for the coding platforms. It waits at most 15 seconds, so the user does not wait too long,
 * and it never follows a redirect to another page.
 */
@Configuration
public class PlatformHttpConfig {

    @Bean
    public RestClient platformRestClient(RestClient.Builder builder) {
        ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.defaults()
                .withConnectTimeout(Duration.ofSeconds(10))
                .withReadTimeout(Duration.ofSeconds(15))
                .withRedirects(ClientHttpRequestFactorySettings.Redirects.DONT_FOLLOW);

        return builder
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(settings))
                .defaultHeader(HttpHeaders.USER_AGENT, "Mozilla/5.0 (compatible; study-notes-app)")
                .build();
    }
}
