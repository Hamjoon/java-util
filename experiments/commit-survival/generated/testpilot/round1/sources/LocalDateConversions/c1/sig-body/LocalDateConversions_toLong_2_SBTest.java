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
        // Arrange – a mock Converter (not used for the types we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Instant – should be converted directly to epoch milli
        Instant instant = Instant.now();
        long expectedInstantMillis = instant.toEpochMilli();
        long actualInstantMillis = LocalDateConversions.toLong(instant, mockConverter);
        assertEquals("Instant should be converted to its epoch milli value", expectedInstantMillis, actualInstantMillis);

        // 2. java.util.Date – should be converted via Date.toInstant()
        Date date = new Date();
        long expectedDateMillis = date.toInstant().toEpochMilli();
        long actualDateMillis = LocalDateConversions.toLong(date, mockConverter);
        assertEquals("Date should be converted to its epoch milli value", expectedDateMillis, actualDateMillis);
    }
}
