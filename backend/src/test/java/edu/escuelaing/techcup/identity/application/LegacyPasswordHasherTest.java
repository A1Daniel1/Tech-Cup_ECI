package edu.escuelaing.techcup.identity.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LegacyPasswordHasherTest {

    private final LegacyPasswordHasher hasher = new LegacyPasswordHasher();

    @Test
    void producesAStableDigestForImportedAccounts() {
        String digest = hasher.hash("TechCup2026*");

        assertThat(digest).hasSize(32);
        assertThat(hasher.matches("TechCup2026*", digest)).isTrue();
        assertThat(hasher.matches("otra-clave-distinta", digest)).isFalse();
    }
}
