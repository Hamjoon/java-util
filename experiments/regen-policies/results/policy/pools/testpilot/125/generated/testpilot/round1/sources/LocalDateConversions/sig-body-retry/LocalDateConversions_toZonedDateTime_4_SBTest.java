package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.LocalTime;

/**
 * Tests the {@code LocalDateConversions.toZonedDateTime(Object, Converter)} method.
 */
public class LocalDateConversions_toZonedDateTime_4_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known LocalDate and a mock Converter that returns a known ZoneId
        LocalDate inputDate = LocalDate.of(2023, 5, 15);
        ZoneId expectedZone = ZoneId.of("UTC");

        // Mock the Converter with deep stubs so we can stub getOptions().getZoneId()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(expectedZone);

        // Act: perform the conversion
        ZonedDateTime actual = LocalDateConversions.toZonedDateTime(inputDate, converter);

        // Assert: the result should be midnight of the given date in the expected zone
        ZonedDateTime expected = ZonedDateTime.of(inputDate, LocalTime.MIDNIGHT, expectedZone);
        assertEquals("The ZonedDateTime produced by toZonedDateTime is incorrect.", expected, actual);
    }
}
