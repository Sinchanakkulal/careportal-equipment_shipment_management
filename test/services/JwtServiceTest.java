package services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import models.User;
import services.JwtService;
class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    /** Runs before EVERY test: a fresh JwtService with test settings. */
    @BeforeEach
    void setUp() {
        Config config = ConfigFactory.parseString(
                "jwt.secret = \"test-secret-test-secret-test-secret-123\"\n" +
                "jwt.expiryMinutes = 60");
        jwtService = new JwtService(config);

        user = new User();
        user.setUsername("sinchana123");
    }

    @Test
    void validTokenGivesBackTheUsername() {
        String token = jwtService.createToken(user);

        Optional<String> result = jwtService.getUsername(token);

        assertEquals(Optional.of("sinchana123"), result);
    }

    @Test
    void changedTokenIsRejected() {
        String token = jwtService.createToken(user);
        String changed = token.substring(0, token.length() - 5) + "AAAAA";   // damage the signature

        assertTrue(jwtService.getUsername(changed).isEmpty());
    }

    @Test
    void nullAndEmptyTokensAreRejected() {
        assertTrue(jwtService.getUsername(null).isEmpty());
        assertTrue(jwtService.getUsername("").isEmpty());
    }

    @Test
    void expiredTokenIsRejected() {
        Config shortLived = ConfigFactory.parseString(
                "jwt.secret = \"test-secret-test-secret-test-secret-123\"\n" +
                "jwt.expiryMinutes = -1");                // already expired when created
        JwtService expiredService = new JwtService(shortLived);

        String token = expiredService.createToken(user);

        assertTrue(expiredService.getUsername(token).isEmpty());
    }

    @Test
    void tokenFromAnotherSecretIsRejected() {
        Config other = ConfigFactory.parseString(
                "jwt.secret = \"another-secret-another-secret-another-1\"\n" +
                "jwt.expiryMinutes = 60");
        String foreignToken = new JwtService(other).createToken(user);

        assertTrue(jwtService.getUsername(foreignToken).isEmpty());
    }
}