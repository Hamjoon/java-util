package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toString_4_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a ByteBuffer containing the UTF‑8 bytes for "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        ByteBuffer byteBuffer = ByteBuffer.wrap(helloBytes);

        // A simple Converter that knows how to turn a ByteBuffer into a CharBuffer
        Converter converter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> to) {
                if (from instanceof ByteBuffer && to == CharBuffer.class) {
                    // Duplicate the buffer so we don't disturb the original position/limit
                    ByteBuffer duplicate = ((ByteBuffer) from).duplicate();
                    CharBuffer charBuffer = StandardCharsets.UTF_8.decode(duplicate);
                    return (T) charBuffer;
                }
                throw new IllegalArgumentException("Unsupported conversion");
            }
        };

        // Act: invoke the method under test
        String result = ByteBufferConversions.toString(byteBuffer, converter);

        // Assert: the resulting string matches the original content
        assertEquals("hello", result);
    }
}
