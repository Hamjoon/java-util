package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ByteBufferConversions#toCharBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // ----- arrange -------------------------------------------------------
        // Mock the Converter hierarchy so that getOptions().getCharset() returns UTF‑8.
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Input data – a simple String that will be turned into a ByteBuffer
        // inside ByteBufferConversions#toByteBuffer and then decoded back.
        String original = "Hello, ByteBuffer! こんにちは";

        // ----- act -----------------------------------------------------------
        CharBuffer result = ByteBufferConversions.toCharBuffer(original, mockConverter);

        // ----- assert --------------------------------------------------------
        assertNotNull("Resulting CharBuffer must not be null", result);
        assertEquals("Decoded characters must match the original string",
                     original, result.toString());

        // Verify that the charset was actually queried (helps ensure the mock
        // was used and the method under test exercised the expected path).
        Mockito.verify(mockConverter).getOptions();
        Mockito.verify(mockOptions).getCharset();
    }
}
