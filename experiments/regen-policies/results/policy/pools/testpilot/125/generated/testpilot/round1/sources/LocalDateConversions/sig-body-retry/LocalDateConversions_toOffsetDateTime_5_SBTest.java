package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class LocalDateConversions_toOffsetDateTime_5_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a known LocalDate and a fixed TimeZone (GMT+02:00)
        LocalDate inputDate = LocalDate.of(2023, 1, 15);
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");   // +02:00 offset, no DST complications

        // Mock the Converter and its Options to return the TimeZone above
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(tz);

        // Act – invoke the method under test
        OffsetDateTime result = LocalDateConversions.toOffsetDateTime(inputDate, converter);

        // Build the expected OffsetDateTime manually
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = OffsetDateTime.of(inputDate, LocalTime.MIDNIGHT, expectedOffset);

        // Assert – the result matches the expected value
        assertEquals("OffsetDateTime should have the same date as the input LocalDate",
                     expected.toLocalDate(), result.toLocalDate());
        assertEquals("OffsetDateTime should have midnight time",
                     LocalTime.MIDNIGHT, result.toLocalTime());
        assertEquals("OffsetDateTime should have the correct zone offset derived from the TimeZone",
                     expected.getOffset(), result.getOffset());
        assertEquals("Full OffsetDateTime should match the expected value", expected, result);
    }
}
