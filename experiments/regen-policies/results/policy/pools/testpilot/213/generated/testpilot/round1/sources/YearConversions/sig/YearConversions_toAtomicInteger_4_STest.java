package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger() {
        // Mock Converter – will be used only for the String case
        Converter mockConverter = mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Convert a java.time.Year instance – the converter should NOT be used.
        // --------------------------------------------------------------------
        Year year = Year.of(1999);
        AtomicInteger resultFromYear = YearConversions.toAtomicInteger(year, mockConverter);
        assertNotNull("Result should not be null for a valid Year", resultFromYear);
        assertEquals("AtomicInteger value should match Year value", 1999, resultFromYear.get());
        // Verify that the mock converter was never invoked for this path
        verifyNoInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2. Convert a String representation of a year – the converter should be used.
        // --------------------------------------------------------------------
        String yearString = "2020";
        // Stub the converter to return the integer value when asked to convert the string
        when(mockConverter.convert(yearString, Integer.class)).thenReturn(2020);
        AtomicInteger resultFromString = YearConversions.toAtomicInteger(yearString, mockConverter);
        assertNotNull("Result should not be null for a valid String", resultFromString);
        assertEquals("AtomicInteger value should match converted Integer", 2020, resultFromString.get());
        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(yearString, Integer.class);

        // --------------------------------------------------------------------
        // 3. Convert a null input – should return null (no conversion attempted).
        // --------------------------------------------------------------------
        AtomicInteger resultFromNull = YearConversions.toAtomicInteger(null, mockConverter);
        assertNull("Result should be null when input is null", resultFromNull);
        // No additional interactions should have occurred beyond the previous call
        verifyNoMoreInteractions(mockConverter);
    }
}
