package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter that will return a known ZonedDateTime
        Converter converter = mock(Converter.class);
        ZonedDateTime knownZdt = ZonedDateTime.of(
                LocalDateTime.of(2023, 8, 15, 10, 15, 30),
                ZoneId.of("Europe/Paris")
        );

        // When the converter is asked to convert a String (or a ZonedDateTime) to ZonedDateTime,
        // return the known ZonedDateTime.
        when(converter.convert(anyString(), eq(ZonedDateTime.class))).thenReturn(knownZdt);
        when(converter.convert(eq(knownZdt), eq(ZonedDateTime.class))).thenReturn(knownZdt);

        // Act – call the method under test with a String representation
        LocalDate resultFromString = ZonedDateTimeConversions.toLocalDate("2023-08-15T10:15:30+02:00[Europe/Paris]", converter);

        // Act – call the method under test with a ZonedDateTime instance directly
        LocalDate resultFromZdt = ZonedDateTimeConversions.toLocalDate(knownZdt, converter);

        // Assert – both calls should yield the same LocalDate (the date part of knownZdt)
        LocalDate expected = LocalDate.of(2023, 8, 15);
        assertEquals("LocalDate extracted from String input is incorrect", expected, resultFromString);
        assertEquals("LocalDate extracted from ZonedDateTime input is incorrect", expected, resultFromZdt);

        // Verify that the mock Converter was used as expected
        verify(converter, atLeastOnce()).convert(anyString(), eq(ZonedDateTime.class));
        verify(converter, atLeastOnce()).convert(eq(knownZdt), eq(ZonedDateTime.class));
    }
}
