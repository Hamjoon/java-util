package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toOffsetDateTime_2_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known LocalDateTime
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 34, 56);

        // Mock a Converter that returns a TimeZone with a +02:00 offset (7200000 ms)
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        // The method under test uses: converter.getOptions().getTimeZone().getOffset(System.currentTimeMillis())
        when(converter.getOptions()
                     .getTimeZone()
                     .getOffset(Mockito.anyLong()))
                .thenReturn(7_200_000); // 2 hours in milliseconds

        // Act: perform the conversion
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, converter);

        // Assert: the result should have the same date‑time fields and a +02:00 offset
        OffsetDateTime expected = ldt.atOffset(ZoneOffset.ofHours(2));
        assertEquals("OffsetDateTime should match expected value", expected, result);
    }
}
