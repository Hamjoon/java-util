package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link StringConversions#toInstant(Object, Converter)}.
 */
public class StringConversions_toInstant_38_STest {

    /** A minimal {@link Converter} implementation that supplies empty options. */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }

        // All other methods of the Converter interface are not needed for the
        // toInstant() tests and therefore default to throwing an
        // UnsupportedOperationException if they are ever invoked.
        @Override public <T> T convert(Object source, Class<T> target) { throw new UnsupportedOperationException(); }
        @Override public <T> T convert(Object source, Class<T> target, Map<String, Object> options) { throw new UnsupportedOperationException(); }
        @Override public void register(Class<?> sourceClass, Class<?> targetClass, ConverterFunction<?, ?> function) { throw new UnsupportedOperationException(); }
        @Override public void register(Class<?> sourceClass, Class<?> targetClass, ConverterFunction<?, ?> function, boolean replace) { throw new UnsupportedOperationException(); }
        @Override public void unregister(Class<?> sourceClass, Class<?> targetClass) { throw new UnsupportedOperationException(); }
        @Override public boolean isRegistered(Class<?> sourceClass, Class<?> targetClass) { throw new UnsupportedOperationException(); }
    };

    @Test
    public void testToInstant() {
        // 1. ISO‑8601 string
        Instant fromString = StringConversions.toInstant("2023-01-02T03:04:05Z", DUMMY_CONVERTER);
        assertEquals(Instant.parse("2023-01-02T03:04:05Z"), fromString);

        // 2. Long representing epoch milliseconds
        long epochMillis = 1609459200123L; // 2021‑01‑01T00:00:00.123Z
        Instant fromLong = StringConversions.toInstant(epochMillis, DUMMY_CONVERTER);
        assertEquals(Instant.ofEpochMilli(epochMillis), fromLong);

        // 3. java.util.Date instance
        Date date = new Date(0L); // epoch start
        Instant fromDate = StringConversions.toInstant(date, DUMMY_CONVERTER);
        assertEquals(Instant.EPOCH, fromDate);

        // 4. Unsupported type should result in IllegalArgumentException
        try {
            StringConversions.toInstant(new Object(), DUMMY_CONVERTER);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
