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
        // Arrange: the source must be a CharBuffer because CharBufferConversions.toString
        // casts the source to CharBuffer before any conversion.
        CharBuffer source = CharBuffer.wrap("mocked‑value");

        // A mock Converter is supplied, but the implementation does not use it.
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test
        String result = CharBufferConversions.toString(source, mockConverter);

        // Assert: the result should be the string representation of the CharBuffer
        assertEquals("mocked‑value", result);

        // Verify that the converter was not used (the method casts directly)
        verifyNoInteractions(mockConverter);
    }
}
