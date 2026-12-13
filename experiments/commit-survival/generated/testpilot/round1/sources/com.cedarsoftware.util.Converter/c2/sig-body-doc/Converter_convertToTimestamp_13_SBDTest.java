package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link Converter#convertToTimestamp(Object)}.
 */
public class Converter_convertToTimestamp_13_SBDTest {

    @Test
    public void testConvertToTimestamp() {
        // 1. Null input should return null
        assertNull("Null input must produce null output", Converter.convertToTimestamp(null));

        // 2. Converting a java.sql.Timestamp should return an equal Timestamp
        Timestamp originalTs = new Timestamp(1622548800123L); // 2021‑06‑01T12:00:00.123Z
        Timestamp tsResult = Converter.convertToTimestamp(originalTs);
        assertNotNull("Result of converting a Timestamp must not be null", tsResult);
        assertEquals("Converted Timestamp should be equal to the original", originalTs, tsResult);
        assertEquals("Converted Timestamp should have the same epoch millis", originalTs.getTime(), tsResult.getTime());

        // 3. Converting a java.util.Date should produce a Timestamp with the same epoch millis
        Date date = new Date(1622548800456L); // 2021‑06‑01T12:00:00.456Z
        Timestamp fromDate = Converter.convertToTimestamp(date);
        assertNotNull("Result of converting a Date must not be null", fromDate);
        assertEquals("Timestamp from Date must have the same epoch millis as the Date",
                date.getTime(), fromDate.getTime());

        // 4. Converting an ISO‑8601 String should produce the correct Timestamp
        String isoString = "2021-06-01T12:00:00.789Z";
        Timestamp fromString = Converter.convertToTimestamp(isoString);
        assertNotNull("Result of converting an ISO‑8601 String must not be null", fromString);
        Instant expectedInstant = Instant.parse(isoString);
        assertEquals("Timestamp from String must match the parsed Instant epoch millis",
                expectedInstant.toEpochMilli(), fromString.getTime());
    }
}
