package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link StringConversions#toZonedDateTime(Object, Converter)}.
 */
public class StringConversions_toZonedDateTime_33_SBTest {

    /**
     * Verifies that a plain ISO‑8601 date‑time string is correctly converted to a {@link ZonedDateTime}
     * using the {@link ZoneId} supplied by the {@link Converter}'s options.
     */
    @Test
    public void testToZonedDateTime() {
        // Arrange – a simple ISO‑8601 date‑time string without an explicit zone.
        String isoDateTime = "2023-01-01T10:00:00";

        // Create a stub options object that supplies the desired ZoneId.
        class StubOptions {
            private final ZoneId zoneId;
            StubOptions(ZoneId zoneId) { this.zoneId = zoneId; }
            public ZoneId getZoneId() { return zoneId; }
        }

        // Mock a Converter and make it return the stub options.
        Converter converter = Mockito.mock(Converter.class);
        StubOptions stubOptions = new StubOptions(ZoneId.of("UTC"));
        Mockito.when(converter.getOptions()).thenReturn(stubOptions);

        // Act – invoke the method under test.
        ZonedDateTime actual = StringConversions.toZonedDateTime(isoDateTime, converter);

        // Assert – the result should be the same instant interpreted in UTC.
        ZonedDateTime expected = ZonedDateTime.of(2023, 1, 1, 10, 0, 0, 0, ZoneId.of("UTC"));
        assertEquals("The converted ZonedDateTime does not match the expected value.", expected, actual);
        assertEquals("The zone of the converted ZonedDateTime should be UTC.", ZoneId.of("UTC"), actual.getZone());
    }
}
