package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.Collections;
import java.util.Date;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class StringConversions_toLocalDateTime_30_STest {

    /** Simple stub implementation of {@link Converter} that satisfies the
     *  contract required by {@link StringConversions#toLocalDateTime(Object, Converter)}.
     *  Only {@link #getOptions()} is used by the method under test, so the other
     *  methods are implemented as no‑ops or return {@code null}. */
    private static class DummyConverter implements Converter {
        @Override
        public <T> T convert(Object source, Class<T> target) {
            // Not needed for these tests
            return null;
        }

        @Override
        public Map<String, Object> getOptions() {
            // Return an empty, immutable map – the method under test only checks for null.
            return Collections.emptyMap();
        }

        @Override
        public void setOptions(Map<String, Object> options) {
            // No‑op for the stub
        }

        // The real Converter interface contains additional default methods.
        // They are inherited unchanged, so no further implementation is required.
    }

    private static final Converter DUMMY_CONVERTER = new DummyConverter();

    @Test
    public void testToLocalDateTime() {
        // 1. Null input should return null (regardless of converter)
        assertNull(StringConversions.toLocalDateTime(null, null));

        // 2. Converting a LocalDateTime should return the same instance
        LocalDateTime now = LocalDateTime.now();
        assertSame(now, StringConversions.toLocalDateTime(now, DUMMY_CONVERTER));

        // 3. Converting a well‑formed ISO‑8601 string
        String iso = "2023-08-15T12:34:56";
        LocalDateTime expected = LocalDateTime.of(2023, Month.AUGUST, 15, 12, 34, 56);
        LocalDateTime fromString = StringConversions.toLocalDateTime(iso, DUMMY_CONVERTER);
        assertEquals(expected, fromString);

        // 4. Converting a java.util.Date (using the system default zone)
        //    The expected LocalDateTime is derived from the same instant.
        Date date = Date.from(Instant.parse("2023-08-15T12:34:56Z"));
        LocalDateTime fromDate = StringConversions.toLocalDateTime(date, DUMMY_CONVERTER);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        assertEquals(expectedFromDate, fromDate);
    }
}
