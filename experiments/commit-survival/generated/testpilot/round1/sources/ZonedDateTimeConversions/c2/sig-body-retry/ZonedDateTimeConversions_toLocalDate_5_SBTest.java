package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime instance
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                10, 30, 0, 0,              // hour, minute, second, nano
                ZoneId.of("Europe/Paris")  // zone
        );

        // A mock Converter – the method under test may call getOptions().getZoneId(),
        // so we need to stub those calls to avoid a NullPointerException.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("Europe/Paris"));

        // Act: invoke the conversion
        LocalDate actual = ZonedDateTimeConversions.toLocalDate(zonedDateTime, mockConverter);

        // Assert: the LocalDate part matches the original date component
        LocalDate expected = LocalDate.of(2023, 5, 15);
        assertEquals("The LocalDate extracted from ZonedDateTime should match the original date",
                expected, actual);
    }
}
