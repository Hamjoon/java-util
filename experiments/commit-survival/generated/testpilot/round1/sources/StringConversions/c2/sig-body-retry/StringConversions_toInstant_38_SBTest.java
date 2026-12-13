package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * Tests for {@link StringConversions#toInstant(Object, Converter)}.
 */
public class StringConversions_toInstant_38_SBTest {

    /**
     * Minimal {@link Converter} implementation that supplies an empty {@link Options}
     * instance. All other conversion methods are left unsupported because they are
     * not required for the {@code toInstant} tests.
     */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @Override
        public Options getOptions() {
            return new Options();          // empty options – sufficient for the test
        }

        // The remaining methods of the Converter interface are not needed for these
        // tests. Providing default implementations (throwing UnsupportedOperationException)
        // satisfies the compiler while keeping the test focused on {@code toInstant}.
        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        public <T> T convert(Object source, java.lang.reflect.Type target) {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        public Object convert(Object source, Class<?> target, Options options) {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        public Object convert(Object source, java.lang.reflect.Type target, Options options) {
            throw new UnsupportedOperationException("Not used in this test");
        }
    };

    @Test
    public void testToInstant() {
        // Prepare a known instant
        Instant expected = Instant.parse("2023-01-02T03:04:05Z");

        // 1. Convert from an ISO‑8601 string
        String isoString = expected.toString(); // "2023-01-02T03:04:05Z"
        Instant fromString = StringConversions.toInstant(isoString, DUMMY_CONVERTER);
        assertEquals("String conversion failed", expected, fromString);

        // 2. Convert from a java.util.Date
        Date date = Date.from(expected);
        Instant fromDate = StringConversions.toInstant(date, DUMMY_CONVERTER);
        assertEquals("Date conversion failed", expected, fromDate);

        // 3. Convert from a java.time.Instant (should be identity)
        Instant fromInstant = StringConversions.toInstant(expected, DUMMY_CONVERTER);
        assertEquals("Instant conversion failed", expected, fromInstant);

        // 4. Convert from null (should return null)
        assertNull("Null input should return null", StringConversions.toInstant(null, DUMMY_CONVERTER));

        // 5. Convert from an unsupported type (e.g., Integer) – should also return null
        assertNull("Unsupported type should return null", StringConversions.toInstant(12345, DUMMY_CONVERTER));
    }
}
