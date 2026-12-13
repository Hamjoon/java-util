package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toSqlDate(Object, Converter)}.
 */
public class StringConversions_toSqlDate_25_SBTest {

    @Test
    public void testToSqlDate() {
        // 1. Null input should return null (converter is irrelevant)
        assertNull("Null source must produce null", StringConversions.toSqlDate(null, null));

        // 2. java.util.Date should be converted preserving the exact epoch millisecond value
        long epochMillis = 1672531200000L; // 2023‑01‑01T00:00:00Z
        Date utilDate = new Date(epochMillis);
        java.sql.Date sqlFromUtil = StringConversions.toSqlDate(utilDate, null);
        assertNotNull("Conversion from java.util.Date must not be null", sqlFromUtil);
        assertEquals("SQL Date from java.util.Date must match epoch millis",
                new java.sql.Date(epochMillis), sqlFromUtil);

        // 3. java.time.Instant should be converted preserving the exact epoch millisecond value
        long instantMillis = 1672617600000L; // 2023‑01‑02T00:00:00Z
        Instant instant = Instant.ofEpochMilli(instantMillis);
        java.sql.Date sqlFromInstant = StringConversions.toSqlDate(instant, null);
        assertNotNull("Conversion from Instant must not be null", sqlFromInstant);
        assertEquals("SQL Date from Instant must match epoch millis",
                new java.sql.Date(instantMillis), sqlFromInstant);
    }
}
