package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code CharBufferConversions.toByteArray(Object, Converter)} method.
 */
public class CharBufferConversions_toByteArray_2_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange: a string containing ASCII and non‑ASCII characters
        String input = "Hello, 世界";

        // Use the library's default Converter implementation with default options
        Converter converter = new Converter(new ConverterOptions());

        // Act: convert the string to a byte array via CharBufferConversions
        byte[] actual = CharBufferConversions.toByteArray(input, converter);

        // Assert: the result should be the UTF‑8 encoding of the original string
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        assertNotNull("Resulting byte array must not be null", actual);
        assertArrayEquals("Byte array does not match UTF‑8 encoding of the input string", expected, actual);
    }
}
