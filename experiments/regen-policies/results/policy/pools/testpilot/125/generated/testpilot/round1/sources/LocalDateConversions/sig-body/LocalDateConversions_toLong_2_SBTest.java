package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 */
public class LocalDateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Test with an Instant – the result should be its epoch‑millis value.
        Instant instant = Instant.now();
        long expectedInstantMillis = instant.toEpochMilli();
        long actualInstantMillis = LocalDateConversions.toLong(instant, converter);
        assertEquals("Instant conversion to long failed", expectedInstantMillis, actualInstantMillis);

        // 2. Test with a java.util.Date – the result should match Date#getTime().
        Date date = new Date(expectedInstantMillis);
        long actualDateMillis = LocalDateConversions.toLong(date, converter);
        assertEquals("Date conversion to long failed", expectedInstantMillis, actualDateMillis);
    }
}
