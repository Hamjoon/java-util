package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // epoch milliseconds for 2021‑06‑01 00:00:00 UTC
        long epochMillis = 1622505600000L;

        // Convert the epoch milliseconds to a LocalDate (UTC) – the type expected by the conversion method.
        LocalDate localDate = Instant.ofEpochMilli(epochMillis)
                                     .atZone(ZoneOffset.UTC)
                                     .toLocalDate();

        // The conversion logic should turn the LocalDate into a java.sql.Date.
        // No Converter instance is required for this simple case.
        Date sqlDate = LocalDateConversions.toSqlDate(localDate, null);

        // Verify that the returned java.sql.Date represents the same instant.
        assertNotNull("Resulting Date should not be null", sqlDate);
        assertEquals("The time value should match the input epoch milliseconds",
                     epochMillis, sqlDate.getTime());

        // java.sql.Date's toString() returns the date in ISO format (yyyy‑mm‑dd)
        assertEquals("2021-06-01", sqlDate.toString());
    }
}
