package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;

/**
 * Tests for {@link DurationConversions#toTimestamp(Object, Converter)}.
 *
 * The original test attempted to pass a {@link java.sql.Timestamp} directly,
 * which caused a {@code ClassCastException} because {@code DurationConversions}
 * expects a {@link java.time.Duration} (or other supported types) and attempts
 * to cast the input to {@code Duration}.  This revised test only exercises the
 * conversion paths that are supported by the current implementation.
 */
public class DurationConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestampFromDuration() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Pass a java.time.Duration – should be converted to a Timestamp representing the same epoch ms.
        long epochMs = System.currentTimeMillis();
        Duration duration = Duration.ofMillis(epochMs);
        Timestamp expected = new Timestamp(epochMs);

        Timestamp result = DurationConversions.toTimestamp(duration, mockConverter);
        assertNotNull("Result should not be null for Duration input", result);
        assertEquals("Duration should be converted to Timestamp with same epoch ms", expected, result);
    }

    @Test
    public void testToTimestampFromLong() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // 2. Pass a Long representing epoch milliseconds.
        long epochMs = System.currentTimeMillis();
        Timestamp expected = new Timestamp(epochMs);

        Timestamp result = DurationConversions.toTimestamp(Long.valueOf(epochMs), mockConverter);
        assertNotNull("Result should not be null for Long input", result);
        assertEquals("Long epoch ms should be converted to Timestamp", expected, result);
    }

    @Test
    public void testToTimestampFromString() {
        Converter mockConverter = Mockito.mock(Converter.class);

        // 3. Pass a String in the format accepted by Timestamp.valueOf().
        String tsString = "2023-01-01 12:34:56.789";
        Timestamp expected = Timestamp.valueOf(tsString);

        Timestamp result = DurationConversions.toTimestamp(tsString, mockConverter);
        assertNotNull("Result should not be null for String input", result);
        assertEquals("String should be parsed into the correct Timestamp", expected, result);
    }
}
