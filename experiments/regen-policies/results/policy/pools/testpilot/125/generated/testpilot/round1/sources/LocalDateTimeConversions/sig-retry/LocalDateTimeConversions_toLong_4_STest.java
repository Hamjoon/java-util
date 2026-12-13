package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toLong(Object, Converter)}.
 */
public class LocalDateTimeConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1. LocalDateTime → epoch milliseconds (UTC)
        // -----------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 12, 30, 45, 123_000_000); // 123 ms
        long expectedFromLdt = ldt.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();

        // a mock Converter is supplied – it is not used for LocalDateTime,
        // but LocalDateTimeConversions accesses converter.getOptions().getZoneId(),
        // so we must stub those calls.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        long actualFromLdt = LocalDateTimeConversions.toLong(ldt, mockConverter);
        assertEquals("LocalDateTime should be converted to UTC epoch millis",
                     expectedFromLdt, actualFromLdt);

        // -----------------------------------------------------------------
        // 2. java.util.Date → its internal epoch milliseconds
        // -----------------------------------------------------------------
        Date date = new Date(1_600_000_000_000L); // a fixed instant
        long actualFromDate = LocalDateTimeConversions.toLong(date, mockConverter);
        assertEquals("Date#getTime() should be returned unchanged",
                     date.getTime(), actualFromDate);

        // -----------------------------------------------------------------
        // 3. Number (Long) → its long value
        // -----------------------------------------------------------------
        Long number = 123_456_789L;
        long actualFromNumber = LocalDateTimeConversions.toLong(number, mockConverter);
        assertEquals("Number should be converted to its long value",
                     number.longValue(), actualFromNumber);

        // -----------------------------------------------------------------
        // 4. String containing a numeric value → parsed long
        // -----------------------------------------------------------------
        String numericString = "1620000000000";
        long expectedFromString = Long.parseLong(numericString);
        long actualFromString = LocalDateTimeConversions.toLong(numericString, mockConverter);
        assertEquals("String representing a number should be parsed to long",
                     expectedFromString, actualFromString);
    }
}
