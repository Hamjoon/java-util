package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 */
public class NumberConversions_toLocalDate_33_STest {

    @Test
    public void testToLocalDate() {
        // ------------------------------------------------------------
        // 1. Verify conversion from a java.util.Date (direct conversion)
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // java.util.Date representing the epoch (1970‑01‑01)
        Date epochDate = new Date(0L);
        LocalDate expectedFromDate = LocalDate.ofInstant(epochDate.toInstant(), ZoneId.systemDefault());

        // Perform conversion – the mock should NOT be consulted
        LocalDate actualFromDate = NumberConversions.toLocalDate(epochDate, mockConverter);
        assertEquals("Direct conversion from java.util.Date failed", expectedFromDate, actualFromDate);

        // Ensure the mock converter was never invoked for the Date case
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
