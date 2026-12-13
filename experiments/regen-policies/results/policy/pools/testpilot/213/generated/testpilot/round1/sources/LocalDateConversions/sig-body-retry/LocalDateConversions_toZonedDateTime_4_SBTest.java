package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link LocalDateConversions#toZonedDateTime(LocalDate, Converter)}.
 *
 * The original test used a deep‑stubbed {@code Converter} mock which caused Mockito to try
 * to mock {@code java.time.ZoneId}.  {@code ZoneId} is a sealed abstract class and cannot be
 * mocked, resulting in a {@code MockitoException}.  The fix creates a separate mock for the
 * {@code Options} object returned by {@code Converter#getOptions()} and stubs its
 * {@code getZoneId()} method to return a real {@code ZoneId} instance.
 */
public class LocalDateConversions_toZonedDateTime_4_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known LocalDate and a real ZoneId
        LocalDate date = LocalDate.of(2023, 5, 15);
        ZoneId zone = ZoneId.of("America/New_York");

        // Mock the Converter and its Options separately (no deep stubs)
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);

        // Stub the interactions
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(zone);

        // Act: invoke the method under test
        ZonedDateTime actual = LocalDateConversions.toZonedDateTime(date, converter);

        // Assert: the result should be midnight of the given date in the supplied zone
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, zone);
        assertEquals("ZonedDateTime should be midnight of the given LocalDate in the converter's zone",
                     expected, actual);
    }
}
