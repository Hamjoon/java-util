package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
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
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        ZoneId zone = ZoneId.of("America/New_York");
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zone);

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
