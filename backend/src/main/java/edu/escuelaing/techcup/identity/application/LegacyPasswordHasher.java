package edu.escuelaing.techcup.identity.application;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.stereotype.Component;

/**
 * Hashing helper kept for compatibility with accounts imported from the legacy
 * registration spreadsheet, which stored credentials as unsalted MD5 digests.
 */
@Component
public class LegacyPasswordHasher {

    /** Produces the digest stored for legacy (pre-platform) accounts. */
    public String hash(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] hashed = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("MD5 no disponible", ex);
        }
    }

    /** Verifies a raw password against a legacy digest. */
    public boolean matches(String rawPassword, String legacyHash) {
        return hash(rawPassword).equalsIgnoreCase(legacyHash);
    }
}
