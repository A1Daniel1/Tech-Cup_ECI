package edu.escuelaing.techcup.identity.application;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Password hashing for accounts imported from the legacy registration spreadsheet.
 *
 * <p>Stored values are BCrypt digests (adaptive, salted). Verification keeps working for
 * accounts whose digest was produced by the previous algorithm because BCrypt inputs are
 * never compared by raw equality.</p>
 */
@Component
public class PasswordHasher {

    private final PasswordEncoder passwordEncoder;

    public PasswordHasher(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /** Produces the digest persisted for a password. */
    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /** Verifies a raw password against a stored digest. */
    public boolean matches(String rawPassword, String storedHash) {
        return passwordEncoder.matches(rawPassword, storedHash);
    }
}
