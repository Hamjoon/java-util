package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toString_4_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a ByteBuffer containing the UTF‑8 bytes for "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        ByteBuffer byteBuffer = ByteBuffer.wrap(helloBytes);

        // Use a real Converter instance (the library already knows how to convert
        // a ByteBuffer to a CharBuffer using UTF‑8)
        Converter converter = new Converter(new ConverterOptions());

        // Act: invoke the method under test
        String result = ByteBufferConversions.toString(byteBuffer, converter);

        // Assert: the resulting string matches the original content
        assertEquals("hello", result);
    }
}
