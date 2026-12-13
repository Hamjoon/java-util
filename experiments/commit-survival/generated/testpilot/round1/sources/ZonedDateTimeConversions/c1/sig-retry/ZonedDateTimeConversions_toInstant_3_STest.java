package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link ZonedDateTimeConversions#toInstant(Object, Converter)}.
 *
 * The implementation of {@code toInstant} delegates conversion of non‑ZonedDateTime
 * inputs to the supplied {@link Converter}.  Therefore the mock {@code Converter}
 * must be programmed to return a suitable {@link ZonedDateTime} for the test
 * inputs (a {@code Date} and a {@code Long} representing epoch milliseconds).
 */
public class ZonedDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter that knows how to turn Date and Long into ZonedDateTime
        Converter mockConverter = mock(Converter.class);

        // 1. Direct conversion from ZonedDateTime (no converter involvement)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        Instant expectedFromZdt = zdt.toInstant();
        Instant actualFromZdt = ZonedDateTimeConversions.toInstant(zdt, mockConverter);
        assertEquals("Instant derived from ZonedDateTime should match", expectedFromZdt, actualFromZdt);

        // 2. Conversion from java.util.Date via the mock Converter
        Date date = new Date(); // current moment
        ZonedDateTime zdtFromDate = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.of("UTC"));
        when(mockConverter.convert(date, ZonedDateTime.class)).thenReturn(zdtFromDate);
        Instant expectedFromDate = date.toInstant();
        Instant actualFromDate = ZonedDateTimeConversions.toInstant(date, mockConverter);
        assertEquals("Instant derived from java.util.Date should match", expectedFromDate, actualFromDate);

        // 3. Conversion from epoch milliseconds (Long) via the mock Converter
        long epochMillis = 1_600_000_000_000L; // a fixed point in time
        ZonedDateTime zdtFromLong = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.of("UTC"));
        when(mockConverter.convert(epochMillis, ZonedDateTime.class)).thenReturn(zdtFromLong);
        Instant expectedFromLong = Instant.ofEpochMilli(epochMillis);
        Instant actualFromLong = ZonedDateTimeConversions.toInstant(epochMillis, mockConverter);
        assertEquals("Instant derived from epoch milliseconds should match", expectedFromLong, actualFromLong);
    }
}
