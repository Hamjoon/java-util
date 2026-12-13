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
        // Arrange: create a mock Converter that returns a known CharBuffer
        Object source = new Object();
        Converter mockConverter = mock(Converter.class);
        CharBuffer mockBuffer = CharBuffer.wrap("mocked‑value");

        // The Converter contract in Cedar is: <T> T convert(Object from, Class<T> toClass)
        // We set up the mock to return our CharBuffer when asked to convert to CharBuffer.class
        when(mockConverter.convert(eq(source), eq(CharBuffer.class))).thenReturn(mockBuffer);

        // Act: invoke the method under test
        String result = CharBufferConversions.toString(source, mockConverter);

        // Assert: the result should be the string representation of the CharBuffer
        assertEquals("mocked‑value", result);

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(source), eq(CharBuffer.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
