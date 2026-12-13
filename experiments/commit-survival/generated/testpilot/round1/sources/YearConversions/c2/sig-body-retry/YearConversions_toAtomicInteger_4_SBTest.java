package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;

public class YearConversions_toAtomicInteger_4_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: create a mock Converter that will convert a Year to an Integer
        Converter mockConverter = mock(Converter.class);
        Year input = Year.of(2023);
        when(mockConverter.convert(input, Integer.class)).thenReturn(2023);

        // Act: invoke the method under test
        AtomicInteger result = YearConversions.toAtomicInteger(input, mockConverter);

        // Assert: the returned AtomicInteger should contain the expected value
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertEquals("AtomicInteger should contain the converted int value", 2023, result.get());

        // Verify: the mock Converter should have been called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(input, Integer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
