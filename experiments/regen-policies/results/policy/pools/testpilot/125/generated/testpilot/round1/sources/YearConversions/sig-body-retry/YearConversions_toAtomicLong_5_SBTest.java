package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicLong_5_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that pretends to convert a Year to the Integer 2023
        Converter mockConverter = mock(Converter.class);
        Year inputYear = Year.of(2023);
        when(mockConverter.convert(eq(inputYear), eq(Integer.class))).thenReturn(2023);

        // Act – invoke the method under test
        AtomicLong result = YearConversions.toAtomicLong(inputYear, mockConverter);

        // Assert – the returned AtomicLong must contain the value supplied by the mock
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the mocked int value", 2023L, result.get());

        // Verify – the converter's convert method should have been called exactly once with the Year argument
        verify(mockConverter, times(1)).convert(eq(inputYear), eq(Integer.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
