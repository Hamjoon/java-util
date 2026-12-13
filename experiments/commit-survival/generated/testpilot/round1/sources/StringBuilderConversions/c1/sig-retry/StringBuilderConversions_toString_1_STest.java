package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringBuilderConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter
        Converter converter = mock(Converter.class);
        // The Converter API is convert(Object source, Class<T> targetClass)
        when(converter.convert(eq(123), eq(String.class))).thenReturn("converted123");

        // Act – non‑CharSequence input should be delegated to the Converter
        String fromNumber = StringBuilderConversions.toString(123, converter);
        assertEquals("converted123", fromNumber);

        // Act – CharSequence (StringBuilder) input should be turned into a String directly
        StringBuilder sb = new StringBuilder("hello");
        String fromBuilder = StringBuilderConversions.toString(sb, converter);
        assertEquals("hello", fromBuilder);

        // Assert – verify that the Converter was used exactly once for the non‑CharSequence case
        verify(converter, times(1)).convert(eq(123), eq(String.class));
        verifyNoMoreInteractions(converter);
    }
}
