package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link CharArrayConversions#toByteBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toByteBuffer_1_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – create a mock Converter whose Options return UTF‑8 charset
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Input data – a simple char array that should become the bytes for "abc"
        char[] source = new char[] { 'a', 'b', 'c' };

        // Act – invoke the method under test
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, mockConverter);

        // Assert – the buffer should contain the UTF‑8 bytes for "abc"
        assertNotNull("Resulting ByteBuffer must not be null", buffer);
        assertEquals("ByteBuffer should contain exactly 3 bytes", 3, buffer.remaining());

        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        byte[] expected = new byte[] { 'a', 'b', 'c' };
        assertArrayEquals("ByteBuffer content does not match expected UTF‑8 bytes", expected, actual);
    }
}
