package com.cedarsoftware.util.convert;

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

        // A mock Converter – the implementation of toByteArray uses the Converter's
        // options to obtain the charset, so we must stub those calls.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act: invoke the method under test
        byte[] actual = CharArrayConversions.toByteArray(source, mockConverter);

        // Assert: the resulting byte array matches the expected UTF‑8 encoding
        assertArrayEquals("Byte array should match UTF‑8 encoding of the char array",
                expected, actual);
    }
}
