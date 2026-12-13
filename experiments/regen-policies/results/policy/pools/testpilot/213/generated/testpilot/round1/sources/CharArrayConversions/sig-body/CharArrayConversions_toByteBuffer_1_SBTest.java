package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toByteBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toByteBuffer_1_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple char array and a mocked Converter that supplies UTF‑8 charset
        char[] source = new char[]{'h', 'e', 'l', 'l', 'o'};
        Converter mockConverter = Mockito.mock(Converter.class);
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act – convert the char array to a ByteBuffer
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, mockConverter);

        // Assert – the buffer contains the UTF‑8 bytes for "hello"
        byte[] expected = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals("ByteBuffer content does not match expected UTF‑8 bytes", expected, actual);
    }
}
