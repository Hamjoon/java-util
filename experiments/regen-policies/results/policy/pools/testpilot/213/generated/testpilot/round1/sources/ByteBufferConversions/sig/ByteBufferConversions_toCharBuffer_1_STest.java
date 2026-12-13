package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteBufferConversions#toCharBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer() {
        // Arrange – a mock Converter that should never be invoked for the supported types
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a plain String
        String sourceString = "TestString";
        CharBuffer fromString = ByteBufferConversions.toCharBuffer(sourceString, mockConverter);
        assertNotNull("Resulting CharBuffer must not be null", fromString);
        assertEquals("CharBuffer length must match source string length",
                     sourceString.length(), fromString.remaining());
        assertEquals("CharBuffer content must equal source string", sourceString, fromString.toString());

        // Verify that the mock Converter was not used for the direct conversion
        Mockito.verifyZeroInteractions(mockConverter);

        // 2️⃣ Convert an already‑existing CharBuffer – the method should return the same instance
        CharBuffer originalBuffer = CharBuffer.wrap("Another");
        CharBuffer fromBuffer = ByteBufferConversions.toCharBuffer(originalBuffer, mockConverter);
        assertSame("When a CharBuffer is supplied, the same instance should be returned",
                   originalBuffer, fromBuffer);

        // Still no interaction with the mock Converter
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
