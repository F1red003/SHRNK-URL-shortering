package com.shrnk.backend.link;

import com.shrnk.backend.config.ShrnkProperties;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Generates random base62 short codes. Random (rather than a shared counter)
 * keeps code generation coordination-free across backend replicas; collisions
 * are handled by the caller via a uniqueness check + retry.
 */
@Component
public class ShortCodeGenerator {

    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private final SecureRandom random = new SecureRandom();
    private final int codeLength;

    public ShortCodeGenerator(ShrnkProperties properties) {
        this.codeLength = properties.codeLength();
    }

    public String generate() {
        StringBuilder sb = new StringBuilder(codeLength);
        for (int i = 0; i < codeLength; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
