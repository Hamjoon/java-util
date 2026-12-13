package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Year;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – create a mock Converter that returns a specific int for given Year inputs
        Converter mockConverter = mock(Converter.class);
        Year yearNonZero = Year.of(2020);
        Year yearZero = Year.of(1999);   // any Year, the mock will return 0 for it
        when(mockConverter.convert(yearNonZero, Integer.class)).thenReturn(5);
        when(mockConverter.convert(yearZero, Integer.class)).thenReturn(0);
        when(mockConverter.convert(null, Integer.class)).thenReturn(0);

        // Act – invoke the method under test with the mocked converter
        AtomicBoolean resultTrue = YearConversions.toAtomicBoolean(yearNonZero, mockConverter);
        AtomicBoolean resultFalse = YearConversions.toAtomicBoolean(yearZero, mockConverter);
        AtomicBoolean resultNull = YearConversions.toAtomicBoolean(null, mockConverter);

        // Assert – verify the AtomicBoolean values are as expected
        assertNotNull("Result should never be null", resultTrue);
        assertTrue("Non‑zero int should produce true", resultTrue.get());

        assertNotNull("Result should never be null", resultFalse);
        assertFalse("Zero int should produce false", resultFalse.get());

        assertNotNull("Result should never be null", resultNull);
        assertFalse("Null input (converted to 0) should produce false", resultNull.get());

        // Verify that the converter was called exactly as we expected
        verify(mockConverter, times(1)).convert(yearNonZero, Integer.class);
        verify(mockConverter, times(1)).convert(yearZero, Integer.class);
        verify(mockConverter, times(1)).convert(null, Integer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
