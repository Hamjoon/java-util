package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class CharBufferConversions_toString_4_SUTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        // Integer should be delegated to the converter
        when(mockConverter.convert(123, String.class)).thenReturn("123");
        // A custom object that the converter knows how to turn into a string
        Object custom = new Object() {
            @Override public String toString() { return "customObject"; }
        };
        when(mockConverter.convert(custom, String.class)).thenReturn("customString");

        // Act & Assert

        // 1. CharBuffer – should be converted directly, converter not used
        CharBuffer cb = CharBuffer.wrap("hello");
        String resultCb = CharBufferConversions.toString(cb, mockConverter);
        assertEquals("hello", resultCb);
        verify(mockConverter, never()).convert(eq(cb), eq(String.class));

        // 2. StringBuilder – direct conversion, no converter call
        StringBuilder sb = new StringBuilder("world");
        String resultSb = CharBufferConversions.toString(sb, mockConverter);
        assertEquals("world", resultSb);
        verify(mockConverter, never()).convert(eq(sb), eq(String.class));

        // 3. Null input – should return null (no conversion)
        assertNull(CharBufferConversions.toString(null, mockConverter));
        verify(mockConverter, never()).convert(isNull(), eq(String.class));

        // 4. Integer – should delegate to the converter
        String resultInt = CharBufferConversions.toString(123, mockConverter);
        assertEquals("123", resultInt);
        verify(mockConverter, times(1)).convert(eq(123), eq(String.class));

        // 5. Arbitrary object – also delegated to the converter
        String resultCustom = CharBufferConversions.toString(custom, mockConverter);
        assertEquals("customString", resultCustom);
        verify(mockConverter, times(1)).convert(eq(custom), eq(String.class));
    }
}
