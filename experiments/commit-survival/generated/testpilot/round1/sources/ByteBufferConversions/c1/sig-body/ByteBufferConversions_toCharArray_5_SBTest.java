package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange: create a ByteBuffer containing the UTF‑8 bytes for the string "JUnitTest"
        String original = "JUnitTest";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        // Act: convert the ByteBuffer to a char[] using the library's Converter
        Converter converter = new Converter(); // default converter provided by the library
        char[] result = ByteBufferConversions.toCharArray(buffer, converter);

        // Assert: the resulting char array must match the original characters
        assertNotNull("Resulting char array should not be null", result);
        assertEquals("Length of result should match original string length",
                original.length(), result.length);
        assertArrayEquals("Converted characters must equal the original string characters",
                original.toCharArray(), result);
    }
}
