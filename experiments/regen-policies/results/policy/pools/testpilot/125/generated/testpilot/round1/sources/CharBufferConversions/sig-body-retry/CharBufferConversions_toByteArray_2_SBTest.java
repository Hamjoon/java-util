package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code CharBufferConversions.toByteArray(Object, Converter)} method.
 */
public class CharBufferConversions_toByteArray_2_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange: a CharBuffer containing a known string
        CharBuffer charBuffer = CharBuffer.wrap("hello world");

        // The expected byte representation (UTF‑8)
        byte[] expectedBytes = "hello world".getBytes(StandardCharsets.UTF_8);
        ByteBuffer byteBuffer = ByteBuffer.wrap(expectedBytes);

        // Mock a Converter that will be asked to convert the CharBuffer to a ByteBuffer
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        // Mock the ConverterOptions used internally by CharBufferConversions
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Stub the conversion from CharBuffer to ByteBuffer
        Mockito.when(converter.convert(Mockito.eq(charBuffer), Mockito.eq(ByteBuffer.class)))
               .thenReturn(byteBuffer);

        // Act: invoke the method under test
        byte[] actual = CharBufferConversions.toByteArray(charBuffer, converter);

        // Assert: the returned byte array matches the expected UTF‑8 bytes
        assertArrayEquals(
                "The byte array returned by toByteArray should match the UTF‑8 encoding of the CharBuffer content",
                expectedBytes,
                actual);
    }
}
