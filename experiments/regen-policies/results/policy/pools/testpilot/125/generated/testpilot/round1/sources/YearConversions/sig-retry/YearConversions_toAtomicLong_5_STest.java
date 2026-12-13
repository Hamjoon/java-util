package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class YearConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // ----- 1. Direct conversion from java.time.Year -----
        Year year = Year.of(2023);
        // The Converter is not needed for a Year instance, but we still pass a mock.
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong resultFromYear = YearConversions.toAtomicLong(year, mockConverter);
        assertNotNull("Result should not be null for a valid Year", resultFromYear);
        assertEquals("AtomicLong value should match the Year value", 2023L, resultFromYear.get());

        // ----- 2. Conversion from a String using the supplied Converter -----
        String yearString = "2024";
        // Configure the mock Converter to return a Year when asked to convert the String.
        Mockito.when(mockConverter.convert(Mockito.eq(yearString), Mockito.eq(Year.class)))
               .thenReturn(Year.of(2024));

        AtomicLong resultFromString = YearConversions.toAtomicLong(yearString, mockConverter);
        assertNotNull("Result should not be null for a convertible String", resultFromString);
        assertEquals("AtomicLong value should match the converted Year value", 2024L, resultFromString.get());

        // Verify that the mock Converter was actually invoked for the String case.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(yearString), Mockito.eq(Year.class));
    }
}
