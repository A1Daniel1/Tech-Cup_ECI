package edu.escuelaing.techcup.identity.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordHasherTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private final PasswordHasher hasher = new PasswordHasher(encoder);

    @Test
    void storesASaltedDigestInsteadOfTheRawPassword() {
        String digest = hasher.hash("TechCup2026*");

        assertThat(digest).isNotEqualTo("TechCup2026*");
        assertThat(digest).startsWith("$2");
        assertThat(hasher.matches("TechCup2026*", digest)).isTrue();
        assertThat(hasher.matches("otra-clave-distinta", digest)).isFalse();
    }

    @Test
    void producesADifferentDigestForTheSamePassword() {
        assertThat(hasher.hash("TechCup2026*")).isNotEqualTo(hasher.hash("TechCup2026*"));
    }
}
