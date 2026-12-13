package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toCharArray_5_SBTest {

    @Test
    public void testToCharArray() {
        // Arrange – a non‑empty ByteBuffer containing UTF‑8 encoded characters
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        ByteBuffer helloBuffer = ByteBuffer.wrap(helloBytes);
        Converter converter = new Converter(new ConverterOptions());   // default converter from the library

        // Act
        char[] helloChars = ByteBufferConversions.toCharArray(helloBuffer, converter);

        // Assert – the resulting char array matches the original characters
        assertArrayEquals(new char[]{'h', 'e', 'l', 'l', 'o'}, helloChars);

        // Arrange – an empty ByteBuffer
        ByteBuffer emptyBuffer = ByteBuffer.allocate(0);

        // Act
        char[] emptyChars = ByteBufferConversions.toCharArray(emptyBuffer, converter);

        // Assert – conversion of an empty buffer yields an empty char array
        assertNotNull(emptyChars);
        assertEquals(0, emptyChars.length);
    }
}
