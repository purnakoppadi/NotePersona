package com.notepersona;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.http.client.HttpClientAutoConfiguration;
import org.springframework.boot.autoconfigure.web.client.RestClientAutoConfiguration;
import org.springframework.boot.http.client.ClientHttpRequestFactorySettings;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.web.client.RestClient;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that the timeouts in application.yml are used by the HTTP client that calls Gemini. */
class HttpClientTimeoutTest {

    @Test
    void applicationYmlSetsTimeoutsAndEachInjectionGetsItsOwnBuilder() {
        // Starts only the small part of Spring Boot that builds the HTTP client, with our real application.yml
        new ApplicationContextRunner()
                .withInitializer(new ConfigDataApplicationContextInitializer())
                .withConfiguration(AutoConfigurations.of(
                        HttpClientAutoConfiguration.class,
                        RestClientAutoConfiguration.class
                ))
                .run(context -> {
                    ClientHttpRequestFactorySettings settings = context.getBean(ClientHttpRequestFactorySettings.class);
                    assertThat(settings.connectTimeout()).isEqualTo(Duration.ofSeconds(10));
                    assertThat(settings.readTimeout()).isEqualTo(Duration.ofSeconds(90));

                    assertThat(context.getBean(RestClient.Builder.class))
                            .isNotSameAs(context.getBean(RestClient.Builder.class));
                });
    }
}
