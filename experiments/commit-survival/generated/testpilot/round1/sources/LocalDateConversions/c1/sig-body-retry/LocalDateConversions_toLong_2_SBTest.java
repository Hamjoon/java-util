package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 */
public class LocalDateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (not used for the types we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. LocalDate – should be converted to epoch milli at start of day UTC
        LocalDate localDate = LocalDate.now();
        long expectedLocalDateMillis = localDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long actualLocalDateMillis = LocalDateConversions.toLong(localDate, mockConverter);
        assertEquals("LocalDate should be converted to its epoch milli value", expectedLocalDateMillis, actualLocalDateMillis);

        // 2. LocalDateTime – should be converted to epoch milli using the system default zone
        LocalDateTime localDateTime = LocalDateTime.now();
        long expectedLocalDateTimeMillis = localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        long actualLocalDateTimeMillis = LocalDateConversions.toLong(localDateTime, mockConverter);
        assertEquals("LocalDateTime should be converted to its epoch milli value", expectedLocalDateTimeMillis, actualLocalDateTimeMillis);
    }
}
