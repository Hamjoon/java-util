package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Date;
import java.time.Instant;

import static org.junit.Assert.*;

public class Converter_convertToDate_15_SBTest {

    @Test
    public void testConvertToDate() {
        // 1. Passing a java.util.Date should return the same instance (or an equal one)
        Date now = new Date();
        Date fromDate = Converter.convertToDate(now);
        assertNotNull("Result should not be null for a Date input", fromDate);
        assertEquals("Converted Date should be equal to the original Date", now, fromDate);

        // 2. Passing a Long (epoch milliseconds) should produce a Date with the same epoch
        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date fromLong = Converter.convertToDate(epochMillis);
        assertNotNull("Result should not be null for a Long input", fromLong);
        assertEquals("Converted Date should have the same epoch millis as the Long input",
                     epochMillis, fromLong.getTime());

        // 3. Passing an ISO‑8601 String should be parsed to the correct instant
        String isoString = "2022-12-31T23:59:59Z";
        Date fromString = Converter.convertToDate(isoString);
        assertNotNull("Result should not be null for an ISO‑8601 String input", fromString);
        Date expected = Date.from(Instant.parse(isoString));
        assertEquals("Converted Date should match the expected instant parsed from the String",
                     expected, fromString);
    }
}
