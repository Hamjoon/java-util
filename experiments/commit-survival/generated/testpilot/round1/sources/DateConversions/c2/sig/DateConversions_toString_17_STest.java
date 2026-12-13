package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DateConversions_toString_17_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that simply returns the string representation of the input
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = mock(Converter.class);
        when(mockConverter.convert(123, String.class)).thenReturn("123");
        when(mockConverter.convert(null, String.class)).thenReturn(null);

        // Act – non‑date object should be delegated to the converter
        String resultFromInt = DateConversions.toString(123, mockConverter);
        // Act – null input should return null without invoking the converter (but we allow it to be called)
        String resultFromNull = DateConversions.toString(null, mockConverter);

        // Assert – the conversion result matches the mock's behaviour
        assertEquals("123", resultFromInt);
        assertNull(resultFromNull);

        // Verify – the converter was called exactly once for the integer value
        verify(mockConverter, times(1)).convert(123, String.class);
        // Verify – the converter was called for the null value (implementation may or may not call it)
        verify(mockConverter, atMostOnce()).convert(null, String.class);
        // No other interactions
        verifyNoMoreInteractions(mockConverter);
    }
}
