package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link DurationConversions#toTimestamp(Object, Converter)}.
 */
public class DurationConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // Create a mock Converter – the method under test does not need any
        // specific behavior from it for the cases we cover.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Pass a java.sql.Timestamp – should be returned unchanged (or equal).
        Timestamp nowTs = new Timestamp(System.currentTimeMillis());
        Timestamp resultTs = DurationConversions.toTimestamp(nowTs, mockConverter);
        assertNotNull("Result should not be null for Timestamp input", resultTs);
        assertEquals("Timestamp input should be returned unchanged", nowTs, resultTs);

        // 2. Pass a java.util.Date – should be converted to a Timestamp with same epoch ms.
        Date nowDate = new Date();
        Timestamp expectedFromDate = new Timestamp(nowDate.getTime());
        Timestamp resultFromDate = DurationConversions.toTimestamp(nowDate, mockConverter);
        assertNotNull("Result should not be null for Date input", resultFromDate);
        assertEquals("Date should be converted to Timestamp with same epoch ms",
                expectedFromDate, resultFromDate);

        // 3. Pass a Long representing epoch milliseconds.
        long epochMs = System.currentTimeMillis();
        Timestamp expectedFromLong = new Timestamp(epochMs);
        Timestamp resultFromLong = DurationConversions.toTimestamp(Long.valueOf(epochMs), mockConverter);
        assertNotNull("Result should not be null for Long input", resultFromLong);
        assertEquals("Long epoch ms should be converted to Timestamp",
                expectedFromLong, resultFromLong);

        // 4. Pass a String in the format accepted by Timestamp.valueOf().
        String tsString = "2023-01-01 12:34:56.789";
        Timestamp expectedFromString = Timestamp.valueOf(tsString);
        Timestamp resultFromString = DurationConversions.toTimestamp(tsString, mockConverter);
        assertNotNull("Result should not be null for String input", resultFromString);
        assertEquals("String should be parsed into the correct Timestamp",
                expectedFromString, resultFromString);

        // 5. Pass a java.time.Instant – should be converted to a Timestamp.
        Instant nowInstant = Instant.now();
        Timestamp expectedFromInstant = Timestamp.from(nowInstant);
        Timestamp resultFromInstant = DurationConversions.toTimestamp(nowInstant, mockConverter);
        assertNotNull("Result should not be null for Instant input", resultFromInstant);
        assertEquals("Instant should be converted to the equivalent Timestamp",
                expectedFromInstant, resultFromInstant);
    }
}
