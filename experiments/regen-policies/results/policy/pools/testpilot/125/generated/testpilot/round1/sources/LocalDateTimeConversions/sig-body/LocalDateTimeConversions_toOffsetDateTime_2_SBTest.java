package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link LocalDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toOffsetDateTime_2_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: create a LocalDateTime instance to convert
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);

        // Mock the Converter hierarchy to supply a TimeZone with a known offset (+02:00)
        Converter mockConverter = mock(Converter.class);
        Options mockOptions = mock(Options.class);
        java.util.TimeZone mockTimeZone = mock(java.util.TimeZone.class);

        // Configure the mock chain: converter -> options -> time zone
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(mockTimeZone);
        // TimeZone.getOffset returns milliseconds; +02:00 = 2 * 60 * 60 * 1000 = 7_200_000 ms
        when(mockTimeZone.getOffset(anyLong())).thenReturn(7_200_000);

        // Act: invoke the conversion method
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);

        // Assert: the result should have the same date‑time fields and the expected offset
        OffsetDateTime expected = ldt.atOffset(ZoneOffset.ofHours(2));
        assertEquals("OffsetDateTime should match the expected value with +02:00 offset",
                     expected, result);
    }
}
