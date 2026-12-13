package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toString_4_SBUTest {

    @Test
    public void testToString() {
        // Arrange
        Object source = new Integer(42);
        CharBuffer expectedBuffer = CharBuffer.wrap("converted‑value");

        // Create a mock Converter that returns the expected CharBuffer when asked to convert to CharBuffer.class
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(source, CharBuffer.class)).thenReturn(expectedBuffer);

        // Act
        String result = CharBufferConversions.toString(source, mockConverter);

        // Assert
        assertEquals("converted‑value", result);
        // Verify that the converter was invoked exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(source, CharBuffer.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
