package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateTimeConversions#toSqlDate(Object, Converter)}.
 * The method delegates to {@code toLong(...)} and wraps the result in a {@code java.sql.Date}.
 * By passing a {@code LocalDateTime} we exercise the intended conversion path.
 */
public class LocalDateTimeConversions_toSqlDate_12_SBTest {

    @Test
    public void testToSqlDate() {
        // 2021‑06‑01 00:00:00 UTC as a LocalDateTime (no zone information)
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 0, 0, 0);

        // Convert the LocalDateTime to epoch milliseconds using UTC (the same zone the
        // conversion implementation uses for its toLong(...) step).
        long epochMillis = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();

        // Expected java.sql.Date – the constructor truncates the time‑portion to the date.
        Date expected = new Date(epochMillis);

        // Call the method under test. No Converter is required for this path.
        Date actual = LocalDateTimeConversions.toSqlDate(ldt, null);

        // Verify that the returned Date has the same underlying time value.
        assertEquals("The sql Date should represent the same epoch milliseconds",
                     expected.getTime(), actual.getTime());

        // Also verify that the objects are equal according to Date.equals (which also checks the time value).
        assertEquals("The sql Date objects should be equal", expected, actual);
    }
}
