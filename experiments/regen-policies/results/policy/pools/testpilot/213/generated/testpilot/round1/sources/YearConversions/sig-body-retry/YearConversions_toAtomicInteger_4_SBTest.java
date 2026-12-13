package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicInteger_4_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: create a mock Converter that converts a Year to an Integer
        Converter mockConverter = mock(Converter.class);
        Year inputYear = Year.of(2021);
        Integer expectedInt = 2021;

        // The YearConversions implementation is expected to call
        // converter.convert(inputYear, Integer.class)
        when(mockConverter.convert(inputYear, Integer.class)).thenReturn(expectedInt);

        // Act: invoke the method under test
        AtomicInteger result = YearConversions.toAtomicInteger(inputYear, mockConverter);

        // Assert: the AtomicInteger contains the expected int value
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertEquals("AtomicInteger should contain the converted int value",
                expectedInt.intValue(), result.get());

        // Verify: the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(inputYear, Integer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
