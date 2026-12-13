package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toZonedDateTime(Object, Converter)}.
 */
public class StringConversions_toZonedDateTime_33_STest {

    /**
     * Minimal stub implementation of {@link Converter} that only supplies a non‑null
     * {@link Options} instance. All other methods throw {@link UnsupportedOperationException}
     * because they are not needed for the tests.
     */
    private static class DummyConverter implements Converter {
        private final Options options = new Options();

        @Override
        public Options getOptions() {
            return options;
        }

        // The remaining methods of the Converter interface are not required for the
        // current test suite. They are implemented only to satisfy the compiler.
        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public <T> T convert(Object source, java.lang.reflect.Type target) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public void setOptions(Options options) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public boolean isRegistered(Class<?> source, Class<?> target) {
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = new DummyConverter();

        // 1. Convert an ISO‑8601 string (UTC) to ZonedDateTime
        String isoString = "2023-01-02T03:04:05Z";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);
        ZonedDateTime actualFromString = StringConversions.toZonedDateTime(isoString, converter);
        assertEquals("String conversion failed", expectedFromString, actualFromString);

        // 2. Convert a java.util.Date (instant) to ZonedDateTime using the system default zone
        Date date = Date.from(Instant.parse("2023-01-02T03:04:05Z"));
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        ZonedDateTime actualFromDate = StringConversions.toZonedDateTime(date, converter);
        assertEquals("Date conversion failed", expectedFromDate, actualFromDate);

        // 3. Pass an already‑ZonedDateTime instance – the method should return the same value (or an equal one)
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime actualFromZdt = StringConversions.toZonedDateTime(now, converter);
        assertEquals("ZonedDateTime instance conversion failed", now, actualFromZdt);
    }
}
