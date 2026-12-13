package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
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

    /**
     * Minimal stub of the missing {@code Options} class.
     * It only provides the {@code getZoneId()} method that the conversion code expects.
     */
    static class Options {
        public ZoneId getZoneId() {
            return null;
        }
    }

    @Test
    public void testToZonedDateTime() {
        // Arrange – a known LocalDateTime and a mock Converter that supplies a specific ZoneId
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        ZoneId expectedZone = ZoneId.of("Europe/Paris");

        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(expectedZone);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – convert the LocalDateTime to a ZonedDateTime
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter);

        // Assert – the resulting ZonedDateTime must contain the same local date‑time and the expected zone
        assertEquals("LocalDateTime part should be unchanged", ldt, result.toLocalDateTime());
        assertEquals("ZoneId should be taken from Converter options", expectedZone, result.getZone());

        // Additional check – passing an incompatible type should result in a ClassCastException
        try {
            LocalDateTimeConversions.toZonedDateTime("not a LocalDateTime", mockConverter);
            fail("Expected ClassCastException when source object is not a LocalDateTime");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
