package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class LocalDateTimeConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // Create a mock Converter – the method under test may call
        // converter.getOptions().getZoneId(), so we need to provide a non‑null
        // ConverterOptions instance.
        Converter converter = Mockito.mock(Converter.class);
        when(converter.getOptions()).thenReturn(new ConverterOptions());

        // 1. Convert a LocalDateTime instance.
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5, 123_456_789);
        Timestamp expectedFromLdt = Timestamp.valueOf(ldt);
        Timestamp actualFromLdt = LocalDateTimeConversions.toTimestamp(ldt, converter);
        assertEquals("Timestamp from LocalDateTime should match Timestamp.valueOf()", expectedFromLdt, actualFromLdt);

        // 2. Convert a java.util.Date instance.
        Date date = new Date(1_672_621_445_123L); // 2023‑01‑02 03:04:05.123 GMT
        Timestamp expectedFromDate = new Timestamp(date.getTime());
        Timestamp actualFromDate = LocalDateTimeConversions.toTimestamp(date, converter);
        assertEquals("Timestamp from java.util.Date should use the same epoch millis", expectedFromDate, actualFromDate);

        // 3. Convert a Long representing epoch milliseconds.
        Long epochMillis = 1_672_621_445_123L;
        Timestamp expectedFromLong = new Timestamp(epochMillis);
        Timestamp actualFromLong = LocalDateTimeConversions.toTimestamp(epochMillis, converter);
        assertEquals("Timestamp from Long epoch millis should match", expectedFromLong, actualFromLong);

        // 4. Convert an ISO‑8601 String representation.
        String isoString = "2023-01-02T03:04:05.123456789";
        Timestamp expectedFromString = Timestamp.valueOf(LocalDateTime.parse(isoString));
        Timestamp actualFromString = LocalDateTimeConversions.toTimestamp(isoString, converter);
        assertEquals("Timestamp from ISO‑8601 String should match", expectedFromString, actualFromString);
    }
}
