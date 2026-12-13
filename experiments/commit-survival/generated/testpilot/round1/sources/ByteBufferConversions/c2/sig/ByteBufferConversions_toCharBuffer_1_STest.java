package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class ByteBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer() {
        // Arrange: a UTF‑8 encoded byte array representing the string "Hello, World!"
        byte[] source = "Hello, World!".getBytes(StandardCharsets.UTF_8);

        // Use a mock Converter – the conversion performed by toCharBuffer for a byte[]
        // does not depend on the Converter, so a simple mock is sufficient.
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act: invoke the method under test
        CharBuffer result = ByteBufferConversions.toCharBuffer(source, mockConverter);

        // Assert: the CharBuffer contains the expected characters
        assertNotNull("Resulting CharBuffer should not be null", result);
        assertEquals("Hello, World!", result.toString());
    }
}
