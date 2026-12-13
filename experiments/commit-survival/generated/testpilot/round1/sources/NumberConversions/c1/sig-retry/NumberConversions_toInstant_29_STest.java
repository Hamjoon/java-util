package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toInstant(Object, Converter)}.
 */
public class NumberConversions_toInstant_29_STest {

    @Test
    public void testToInstant() {
        // Create a dummy Converter – the current implementation of toInstant does not use it,
        // but the method signature requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Long representing epoch milliseconds → Instant.EPOCH
        Instant fromLongZero = NumberConversions.toInstant(0L, converter);
        assertEquals("Long 0 should map to Instant.EPOCH", Instant.EPOCH, fromLongZero);

        // 2. Long representing a specific epoch millisecond value
        long epochMilli = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        Instant expectedFromLong = Instant.ofEpochMilli(epochMilli);
        Instant fromLong = NumberConversions.toInstant(epochMilli, converter);
        assertEquals("Long epoch milliseconds should be converted correctly", expectedFromLong, fromLong);

        // 3. java.util.Date → same Instant as the underlying epoch milliseconds
        // The current implementation of NumberConversions.toInstant expects a Number,
        // so we pass the epoch milli value extracted from the Date.
        Date date = Date.from(expectedFromLong);
        Instant fromDate = NumberConversions.toInstant(date.getTime(), converter);
        assertEquals("Date's epoch milliseconds should be converted to the same Instant", expectedFromLong, fromDate);

        // 4. ISO‑8601 String → parsed Instant
        String isoString = "2020-09-13T12:26:40Z";
        Instant expectedFromString = Instant.parse(isoString);
        Instant fromString = NumberConversions.toInstant(isoString, converter);
        assertEquals("ISO‑8601 string should be parsed to the correct Instant", expectedFromString, fromString);
    }
}
