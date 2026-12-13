package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class CharBufferConversions_toByteBuffer_3_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange ------------------------------------------------------------
        // Mock a Converter and its Options so that getCharset() returns UTF‑16BE
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Charset testCharset = StandardCharsets.UTF_16BE;

        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(testCharset);

        String input = "AB"; // simple ASCII characters – their UTF‑16BE representation is predictable

        // Expected ByteBuffer (big‑endian UTF‑16) : 0x00 0x41 0x00 0x42
        byte[] expectedBytes = input.getBytes(testCharset);
        ByteBuffer expected = ByteBuffer.wrap(expectedBytes);

        // Act ----------------------------------------------------------------
        ByteBuffer actual = CharBufferConversions.toByteBuffer(input, mockConverter);

        // Assert -------------------------------------------------------------
        // Reset positions so that equals() compares the full content
        expected.rewind();
        actual.rewind();

        assertEquals("ByteBuffer content does not match expected UTF‑16BE encoding",
                expected, actual);

        // Verify that the converter's options were consulted exactly once
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockOptions, Mockito.times(1)).getCharset();
    }
}
