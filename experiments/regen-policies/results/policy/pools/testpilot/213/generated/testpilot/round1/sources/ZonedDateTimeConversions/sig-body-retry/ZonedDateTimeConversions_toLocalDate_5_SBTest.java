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
        // Arrange – a mock Converter that will simply return the ZonedDateTime it receives.
        Converter converter = mock(Converter.class);
        ZonedDateTime knownZdt = ZonedDateTime.of(
                LocalDateTime.of(2023, 8, 15, 10, 15, 30),
                ZoneId.of("Europe/Paris")
        );

        // The conversion method is expected to be called with a ZonedDateTime and return the same instance.
        when(converter.convert(eq(knownZdt), eq(ZonedDateTime.class))).thenReturn(knownZdt);

        // Act – call the method under test with a ZonedDateTime instance directly.
        LocalDate result = ZonedDateTimeConversions.toLocalDate(knownZdt, converter);

        // Assert – the result should be the date part of the known ZonedDateTime.
        LocalDate expected = LocalDate.of(2023, 8, 15);
        assertEquals("LocalDate extracted from ZonedDateTime input is incorrect", expected, result);

        // Verify that the mock Converter was used as expected.
        verify(converter, atLeastOnce()).convert(eq(knownZdt), eq(ZonedDateTime.class));
    }
}
