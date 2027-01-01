package com.notepersona;

import com.notepersona.config.AppProperties;
import com.notepersona.entity.User;
import com.notepersona.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests the secret of the login tokens: it must be long enough, and only our own tokens are valid. */
class JwtServiceTest {

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "only-31-characters-is-too-short"})
    void serverDoesNotStartWithoutAGoodSecret(String secret) {
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> newService(secret));

        assertThat(error.getMessage()).contains("JWT_SECRET");
    }

    @Test
    void onlyTokensWithOurSecretAreValid() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("asha@example.com");
        user.setName("Asha");
        JwtService ourServer = newService("our-secret-with-more-than-32-characters");
        JwtService otherServer = newService("another-secret-with-more-than-32-characters");

        assertThat(ourServer.parseToken(ourServer.generateToken(user)).userId()).isEqualTo(user.getId());
        assertThat(ourServer.parseToken(otherServer.generateToken(user))).isNull();
        assertThat(ourServer.parseToken("not a token")).isNull();
    }

    private JwtService newService(String secret) {
        AppProperties properties = new AppProperties();
        properties.getJwt().setSecret(secret);
        return new JwtService(properties);
    }
}
