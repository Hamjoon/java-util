package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toZonedDateTime_4_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known LocalDate and a Converter whose options return a specific ZoneId
        LocalDate date = LocalDate.of(2023, 5, 15);
        ZoneId zone = ZoneId.of("America/New_York");

        // Create a mock Converter and a mock Options (the type returned by Converter#getOptions())
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);

        // Wire the mocks together
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zone);

        // Act: invoke the conversion method
        ZonedDateTime actual = LocalDateConversions.toZonedDateTime(date, converter);

        // Assert: the result should be midnight of the given date in the supplied zone
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, zone);
        assertEquals("ZonedDateTime should match expected value", expected, actual);
        assertEquals("ZoneId should be the one supplied by the converter", zone, actual.getZone());
        assertEquals("Hour should be midnight (0)", 0, actual.getHour());
        assertEquals("Minute should be zero", 0, actual.getMinute());
        assertEquals("Second should be zero", 0, actual.getSecond());
    }
}
