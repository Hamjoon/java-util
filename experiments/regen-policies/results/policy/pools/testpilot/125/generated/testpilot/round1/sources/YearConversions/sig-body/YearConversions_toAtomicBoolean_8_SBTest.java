package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicBoolean_8_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – create a mock Converter that returns a specific int for given inputs
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("nonzero", Integer.class)).thenReturn(5);
        when(mockConverter.convert("zero", Integer.class)).thenReturn(0);
        when(mockConverter.convert(null, Integer.class)).thenReturn(0);

        // Act – invoke the method under test with the mocked converter
        AtomicBoolean resultTrue = YearConversions.toAtomicBoolean("nonzero", mockConverter);
        AtomicBoolean resultFalse = YearConversions.toAtomicBoolean("zero", mockConverter);
        AtomicBoolean resultNull = YearConversions.toAtomicBoolean(null, mockConverter);

        // Assert – verify the AtomicBoolean values are as expected
        assertNotNull("Result should never be null", resultTrue);
        assertTrue("Non‑zero int should produce true", resultTrue.get());

        assertNotNull("Result should never be null", resultFalse);
        assertFalse("Zero int should produce false", resultFalse.get());

        assertNotNull("Result should never be null", resultNull);
        assertFalse("Null input (converted to 0) should produce false", resultNull.get());

        // Verify that the converter was called exactly as we expected
        verify(mockConverter, times(1)).convert("nonzero", Integer.class);
        verify(mockConverter, times(1)).convert("zero", Integer.class);
        verify(mockConverter, times(1)).convert(null, Integer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
