package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;

/**
 * Fixed test for {@link InstantConversions#toLocalTime(Object, Converter)}.
 * <p>
 * The original test passed {@code null} for the {@code Converter} argument,
 * which caused a {@link NullPointerException} inside the conversion utility.
 * This version supplies a minimal stub implementation of {@link Converter}
 * that satisfies the method contract without affecting the conversion logic.
 */
public class InstantConversions_toLocalTime_15_STest {

    /** Simple stub that satisfies the {@link Converter} contract used by the test. */
    private static class DummyConverter implements Converter {
        @Override
        public Options getOptions() {
            // No special options are required for the test.
            return null;
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            // This method is never invoked by the code paths exercised in this test.
            return null;
        }
    }

    @Test
    public void testToLocalTime() {
        DummyConverter dummy = new DummyConverter();

        // 1. Null input should return null (converter must be non‑null)
        assertNull(InstantConversions.toLocalTime(null, dummy));

        // 2. Convert a LocalDateTime – the time component should be extracted unchanged
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 14, 30, 45);
        LocalTime fromLdt = InstantConversions.toLocalTime(ldt, dummy);
        assertEquals(LocalTime.of(14, 30, 45), fromLdt);

        // 3. Convert a java.util.Date – the conversion uses the system default time‑zone.
        //    To make the test deterministic we temporarily set the default zone to UTC.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            Date date = Date.from(Instant.parse("2023-05-10T14:30:45Z"));
            LocalTime fromDate = InstantConversions.toLocalTime(date, dummy);
            assertEquals(LocalTime.of(14, 30, 45), fromDate);
        } finally {
            TimeZone.setDefault(originalZone);
        }
    }
}
