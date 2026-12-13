package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateConversions#toDate(Object, Converter)}.
 */
public class LocalDateConversions_toDate_11_STest {

    /**
     * Minimal {@link Converter} implementation used only to satisfy the
     * non‑null requirement of {@code LocalDateConversions.toDate(...)}.
     * The {@code convert} method is never invoked by the method under test,
     * so it simply returns {@code null}.
     */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @Override
        public <T> T convert(Object source, Class<T> target) {
            // Not used in these tests
            return null;
        }
    };

    @Test
    public void testToDate() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1️⃣ Convert a valid LocalDate – should become the start‑of‑day UTC Date
            LocalDate localDate = LocalDate.of(2020, 1, 15);
            Date actual = LocalDateConversions.toDate(localDate, DUMMY_CONVERTER);
            Date expected = Date.from(localDate.atStartOfDay(ZoneOffset.UTC).toInstant());
            assertEquals("The converted Date should match the start of the given LocalDate in UTC",
                         expected, actual);

            // 2️⃣ Null source – conversion should yield null
            assertNull("Converting a null source must return null",
                       LocalDateConversions.toDate(null, DUMMY_CONVERTER));

            // 3️⃣ Non‑LocalDate source – conversion should also return null (method is specific to LocalDate)
            assertNull("Converting an unsupported type must return null",
                       LocalDateConversions.toDate("not a LocalDate", DUMMY_CONVERTER));
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
