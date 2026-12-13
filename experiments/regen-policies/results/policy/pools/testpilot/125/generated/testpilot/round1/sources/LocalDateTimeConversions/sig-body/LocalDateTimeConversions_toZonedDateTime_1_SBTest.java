package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known LocalDateTime and a ZoneId supplied via a mocked Converter
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Mock a Converter that returns an Options object whose getZoneId() returns the desired ZoneId.
        // Use deep stubs so we can stub the chained call converter.getOptions().getZoneId().
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zoneId);

        // Act: invoke the conversion method
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, converter);

        // Assert: the result should be a ZonedDateTime with the same local date‑time and the supplied zone.
        ZonedDateTime expected = ZonedDateTime.of(ldt, zoneId);
        assertEquals("The ZonedDateTime should match the expected value", expected, result);
    }
}
