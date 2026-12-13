package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 */
public class NumberConversions_toLocalDate_33_STest {

    @Test
    public void testToLocalDate() {
        // ------------------------------------------------------------
        // 1. Verify conversion from a Number (direct conversion)
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // Number representing the epoch day (1970‑01‑01)
        Long epochDayNumber = 0L;
        LocalDate expectedFromNumber = LocalDate.ofEpochDay(epochDayNumber);

        // Perform conversion – the mock should NOT be consulted
        LocalDate actualFromNumber = NumberConversions.toLocalDate(epochDayNumber, mockConverter);
        assertEquals("Direct conversion from Number failed", expectedFromNumber, actualFromNumber);

        // Ensure the mock converter was never invoked for the Number case
        Mockito.verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. Verify conversion from a String via the supplied Converter
        // ------------------------------------------------------------
        // Reset mock to have a clean interaction history
        Mockito.reset(mockConverter);

        String dateString = "2022-03-15";
        LocalDate expectedFromString = LocalDate.of(2022, 3, 15);

        // Stub the converter to handle the String → LocalDate conversion
        Mockito.when(mockConverter.convert(dateString, LocalDate.class)).thenReturn(expectedFromString);

        // Perform conversion – this time the mock must be used
        LocalDate actualFromString = NumberConversions.toLocalDate(dateString, mockConverter);
        assertEquals("Conversion via supplied Converter failed", expectedFromString, actualFromString);

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, LocalDate.class);
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
