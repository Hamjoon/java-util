package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class LocalDateConversions_toZonedDateTime_4_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create a LocalDate and a mocked Converter that returns a specific ZoneId
        LocalDate date = LocalDate.of(2023, 5, 15);
        ZoneId expectedZone = ZoneId.of("Europe/Paris");

        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(expectedZone);

        // Act: invoke the method under test
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(date, converter);

        // Assert: the result should be midnight of the given date in the expected zone
        ZonedDateTime expected = ZonedDateTime.of(date, LocalTime.MIDNIGHT, expectedZone);
        assertEquals("ZonedDateTime should match the expected value", expected, result);
    }
}
