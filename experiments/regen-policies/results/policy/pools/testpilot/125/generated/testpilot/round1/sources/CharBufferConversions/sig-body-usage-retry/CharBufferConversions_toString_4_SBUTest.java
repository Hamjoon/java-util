package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toString_4_SBUTest {

    @Test
    public void testToString_WithCharBufferSource_DoesNotUseConverter() {
        // Arrange: source is already a CharBuffer, so the conversion method should simply
        // return its string representation without delegating to the Converter.
        CharBuffer source = CharBuffer.wrap("converted‑value");

        // Create a mock Converter – it should never be invoked for this code path.
        @SuppressWarnings("unchecked")
        Converter<Object, Object> mockConverter = mock(Converter.class);

        // Act
        String result = CharBufferConversions.toString(source, mockConverter);

        // Assert
        assertEquals("converted‑value", result);
        // Verify that the converter was never called.
        verifyNoInteractions(mockConverter);
    }
}
