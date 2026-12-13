package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Arrange – a known LocalDateTime and the expected Instant in UTC
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45, 123_456_789);
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime zdt = ldt.atZone(utc);
        Instant expected = zdt.toInstant();

        // Mock a Converter and its options that will be used by LocalDateTimeConversions.toInstant
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);

        // Stub the options to return the UTC zone
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(utc);

        // The toZonedDateTime implementation inside LocalDateTimeConversions will call
        // converter.convert(from, ZonedDateTime.class). Stub that call.
        when(mockConverter.convert(ldt, ZonedDateTime.class)).thenReturn(zdt);

        // Act – invoke the method under test
        Instant actual = LocalDateTimeConversions.toInstant(ldt, mockConverter);

        // Assert – the Instant returned must match the expected value
        assertEquals("The Instant produced from LocalDateTime should match the expected UTC instant",
                     expected, actual);

        // Verify that the converter was used exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(ldt, ZonedDateTime.class);
        verify(mockConverter, times(1)).getOptions();
        verify(mockOptions, times(1)).getZoneId();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
