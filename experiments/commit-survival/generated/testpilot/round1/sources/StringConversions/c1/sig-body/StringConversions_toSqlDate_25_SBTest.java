package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.util.Date as UtilDate;
import java.time.Instant;

/**
 * Tests for {@link StringConversions#toSqlDate(Object, Converter)}.
 */
public class StringConversions_toSqlDate_25_SBTest {

    @Test
    public void testToSqlDate() {
        // 1. Null input should return null (regardless of converter)
        assertNull("Null source must produce null", StringConversions.toSqlDate(null, null));

        // 2. java.util.Date input – the resulting java.sql.Date must have the same epoch millis
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        UtilDate utilDate = new UtilDate(epochMillis);
        Date sqlDateFromUtil = StringConversions.toSqlDate(utilDate, null);
        assertNotNull("Conversion from java.util.Date should not be null", sqlDateFromUtil);
        assertEquals("Epoch millis must match for java.util.Date conversion",
                epochMillis, sqlDateFromUtil.getTime());

        // 3. java.time.Instant input – the resulting java.sql.Date must have the same epoch millis
        Instant instant = Instant.ofEpochMilli(epochMillis);
        Date sqlDateFromInstant = StringConversions.toSqlDate(instant, null);
        assertNotNull("Conversion from java.time.Instant should not be null", sqlDateFromInstant);
        assertEquals("Epoch millis must match for java.time.Instant conversion",
                epochMillis, sqlDateFromInstant.getTime());

        // 4. Verify that a custom Converter is *not* required for the above cases
        // (passing a mock just to ensure the method tolerates a non‑null converter)
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        Date sqlDateWithMock = StringConversions.toSqlDate(utilDate, mockConverter);
        assertEquals("Result should be identical when a mock Converter is supplied",
                sqlDateFromUtil, sqlDateWithMock);
    }
}
