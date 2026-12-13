package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link CharArrayConversions#toByteArray(Object, Converter)}.
 */
public class CharArrayConversions_toByteArray_6_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange: a character array containing Unicode characters
        char[] source = "Café ☕".toCharArray();

        // Expected UTF‑8 byte representation of the same characters
        byte[] expected = "Café ☕".getBytes(StandardCharsets.UTF_8);

        // A mock Converter – the implementation of toByteArray does not require any
        // interaction with the Converter for a char[] source, but the parameter must be non‑null.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        byte[] actual = CharArrayConversions.toByteArray(source, mockConverter);

        // Assert: the resulting byte array matches the expected UTF‑8 encoding
        assertArrayEquals("Byte array should match UTF‑8 encoding of the char array", expected, actual);
    }
}
