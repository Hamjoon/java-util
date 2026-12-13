package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toSqlDate(Object, Converter)}.
 * The method simply delegates to {@code toLong(...)} and wraps the result in a {@code java.sql.Date}.
 * By passing a plain {@code Long} value we avoid any Converter interaction and can verify the
 * correct {@code Date} instance is produced.
 */
public class LocalDateTimeConversions_toSqlDate_12_SBTest {

    @Test
    public void testToSqlDate() {
        // epoch milliseconds for 2021‑06‑01 00:00:00 UTC
        long epochMillis = 1622505600000L;

        // Expected java.sql.Date (the constructor truncates the time‑portion to the date)
        Date expected = new Date(epochMillis);

        // Call the method under test with a Long value; no Converter is required for this path.
        Date actual = LocalDateTimeConversions.toSqlDate(epochMillis, null);

        // Verify that the returned Date has the same underlying time value.
        assertEquals("The sql Date should represent the same epoch milliseconds", expected.getTime(), actual.getTime());
        // Also verify that the objects are equal according to Date.equals (which also checks the time value).
        assertEquals("The sql Date objects should be equal", expected, actual);
    }
}
