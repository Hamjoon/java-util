package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;

/**
 * Tests for {@link LocalDateConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // epoch milliseconds for 2021‑06‑01 00:00:00 UTC
        long epochMillis = 1622505600000L;
        // Pass a Long directly; the conversion logic should treat it as a numeric value
        // and not require a Converter instance.
        Date sqlDate = LocalDateConversions.toSqlDate(epochMillis, null);

        // Verify that the returned java.sql.Date represents the same instant.
        assertNotNull("Resulting Date should not be null", sqlDate);
        assertEquals("The time value should match the input epoch milliseconds",
                     epochMillis, sqlDate.getTime());

        // java.sql.Date's toString() returns the date in ISO format (yyyy‑mm‑dd)
        assertEquals("2021-06-01", sqlDate.toString());
    }
}
