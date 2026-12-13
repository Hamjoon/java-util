package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toTimestamp(Object, Converter)}.
 */
public class StringConversions_toTimestamp_26_STest {

    @Test
    public void testToTimestamp() {
        // Create a mock Converter – the implementation of toTimestamp does not require any
        // specific behaviour for the tests we are exercising.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should return null.
        assertNull("Null input must produce null", StringConversions.toTimestamp(null, mockConverter));

        // 2. Passing a Timestamp should return the same instance (no conversion needed).
        Timestamp originalTs = new Timestamp(123456789L);
        assertSame("Timestamp input should be returned unchanged",
                originalTs,
                StringConversions.toTimestamp(originalTs, mockConverter));

        // 3. java.util.Date should be converted to a Timestamp with the same epoch milliseconds.
        Date date = new Date(987654321L);
        Timestamp tsFromDate = StringConversions.toTimestamp(date, mockConverter);
        assertEquals("Date should be converted to Timestamp with identical time",
                new Timestamp(date.getTime()),
                tsFromDate);

        // 4. A Number (Long) should be interpreted as epoch milliseconds.
        Long epochMillis = 1_609_459_200_000L; // 2021‑01‑01 00:00:00 UTC
        Timestamp tsFromLong = StringConversions.toTimestamp(epochMillis, mockConverter);
        assertEquals("Long value should be treated as epoch milliseconds",
                new Timestamp(epochMillis),
                tsFromLong);

        // 5. A String representation of a timestamp should be parsed correctly.
        String timestampString = "2023-01-02 03:04:05.123";
        Timestamp expected = DateUtilities.parseTimestamp(timestampString);
        Timestamp tsFromString = StringConversions.toTimestamp(timestampString, mockConverter);
        assertEquals("String should be parsed into the correct Timestamp",
                expected,
                tsFromString);
    }
}
