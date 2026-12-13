package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toCalendar_1_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a BigDecimal representing a known epoch‑millis value
        BigDecimal epochMillis = new BigDecimal("1622505600000"); // 2021‑06‑01T00:00:00Z

        // Mock Converter and its options to provide a non‑null TimeZone
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Use UTC to make the expected instant deterministic
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));

        // Act: invoke the method under test
        Calendar result = BigDecimalConversions.toCalendar(epochMillis, mockConverter);

        // Assert: the conversion yields a Calendar with the expected instant
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar time should match the BigDecimal value",
                epochMillis.longValue(), result.getTimeInMillis());

        // Verify that only the expected methods on the mocks were called
        verify(mockConverter, times(1)).getOptions();
        verify(mockOptions, times(1)).getTimeZone();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
