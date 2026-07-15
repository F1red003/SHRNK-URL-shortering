package com.shrnk.backend.link;

import com.shrnk.backend.config.ShrnkProperties;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ShortCodeGenerator} — no Spring context; the generator
 * is constructed directly with the properties it depends on.
 */
class ShortCodeGeneratorTest {

    private static final Pattern BASE62 = Pattern.compile("^[A-Za-z0-9]+$");

    private static ShortCodeGenerator generatorWithLength(int length) {
        return new ShortCodeGenerator(new ShrnkProperties("http://localhost:8080", length));
    }

    @Test
    void generatesCodesOfTheConfiguredLength() {
        ShortCodeGenerator generator = generatorWithLength(7);
        for (int i = 0; i < 200; i++) {
            assertThat(generator.generate()).hasSize(7);
        }
    }

    @Test
    void honoursAlternativeConfiguredLengths() {
        assertThat(generatorWithLength(4).generate()).hasSize(4);
        assertThat(generatorWithLength(12).generate()).hasSize(12);
    }

    @Test
    void generatesOnlyBase62Characters() {
        ShortCodeGenerator generator = generatorWithLength(7);
        for (int i = 0; i < 1_000; i++) {
            assertThat(generator.generate()).matches(BASE62);
        }
    }

    @Test
    void generatesEffectivelyUniqueCodes() {
        ShortCodeGenerator generator = generatorWithLength(7);
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            codes.add(generator.generate());
        }
        // 62^7 (~3.5e12) keyspace: 10k draws should essentially never collide. The
        // loose bound catches a genuinely broken generator without flaking on the
        // astronomically unlikely stray collision.
        assertThat(codes).hasSizeGreaterThan(9_990);
    }
}
