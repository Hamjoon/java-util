package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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

        // Create a mock Converter and stub its getOptions() call so that
        // CharBufferConversions can obtain a non‑null charset.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions options = new ConverterOptions();
        options.setCharset(StandardCharsets.UTF_8);
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Act: convert the CharBuffer to a byte array
        byte[] actual = CharBufferConversions.toByteArray(source, mockConverter);

        // Assert: the resulting byte array matches the UTF‑8 encoding of the original string
        assertArrayEquals(
                "Byte array should match UTF‑8 encoding of the CharBuffer content",
                expected,
                actual);
    }
}
