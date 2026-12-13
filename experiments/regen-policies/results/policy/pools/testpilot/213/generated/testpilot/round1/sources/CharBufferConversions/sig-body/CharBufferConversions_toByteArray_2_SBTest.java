package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Tests for {@link CharBufferConversions#toByteArray(Object, Converter)}.
 */
public class CharBufferConversions_toByteArray_2_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange: a CharBuffer containing a known string
        CharBuffer source = CharBuffer.wrap("Hello, Cedar!");
        byte[] expected = "Hello, Cedar!".getBytes(StandardCharsets.UTF_8);

        // Use a mock Converter – the implementation under test does not invoke any
        // Converter methods for a CharBuffer, so a simple mock is sufficient.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the CharBuffer to a byte array
        byte[] actual = CharBufferConversions.toByteArray(source, mockConverter);

        // Assert: the resulting byte array matches the UTF‑8 encoding of the original string
        assertArrayEquals("Byte array should match UTF‑8 encoding of the CharBuffer content",
                expected, actual);
    }
}
