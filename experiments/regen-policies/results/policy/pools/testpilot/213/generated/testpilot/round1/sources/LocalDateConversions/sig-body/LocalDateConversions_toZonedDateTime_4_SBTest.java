package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class LocalDateConversions_toZonedDateTime_4_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known LocalDate and a Converter whose options return a specific ZoneId
        LocalDate date = LocalDate.of(2023, 5, 15);
        ZoneId zone = ZoneId.of("America/New_York");

        // Use a deep‑stubbed mock so we can chain getOptions().getZoneId()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zone);

        // Act: invoke the method under test
        ZonedDateTime actual = LocalDateConversions.toZonedDateTime(date, converter);

        // Assert: the result should be midnight of the given date in the supplied zone
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, zone);
        assertEquals("ZonedDateTime should be midnight of the given LocalDate in the converter's zone",
                     expected, actual);
    }
}
