package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toCharBuffer_1_STest {

    @Test
    public void testToCharBuffer() {
        // -------------------------------------------------
        // 1. Convert a simple String – should produce a CharBuffer
        //    containing the same characters.
        // -------------------------------------------------
        ByteBuffer stringAsByteBuffer = ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8));
        CharBuffer fromString = ByteBufferConversions.toCharBuffer(stringAsByteBuffer, null);
        assertNotNull("Resulting CharBuffer from String must not be null", fromString);
        assertEquals("CharBuffer content must match the original String", "hello", fromString.toString());

        // -------------------------------------------------
        // 2. Pass an existing CharBuffer – the method should
        //    return the same instance (no unnecessary copying).
        // -------------------------------------------------
        CharBuffer original = CharBuffer.wrap("world");
        CharBuffer fromCharBuffer = ByteBufferConversions.toCharBuffer(original, null);
        assertSame("When a CharBuffer is supplied, the same instance should be returned", original, fromCharBuffer);

        // -------------------------------------------------
        // 3. Convert a UTF‑8 encoded byte[] – the resulting
        //    CharBuffer must contain the correctly decoded text.
        // -------------------------------------------------
        byte[] utf8Bytes = "abc".getBytes(StandardCharsets.UTF_8);
        CharBuffer fromBytes = ByteBufferConversions.toCharBuffer(utf8Bytes, null);
        assertNotNull("Resulting CharBuffer from byte[] must not be null", fromBytes);
        assertEquals("Decoded CharBuffer must match original text", "abc", fromBytes.toString());

        // -------------------------------------------------
        // 4. Verify that a mocked Converter can be supplied
        //    without affecting the basic conversion logic.
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ByteBuffer mockStringAsByteBuffer = ByteBuffer.wrap("mock".getBytes(StandardCharsets.UTF_8));
        CharBuffer fromStringWithMock = ByteBufferConversions.toCharBuffer(mockStringAsByteBuffer, mockConverter);
        assertNotNull("Resulting CharBuffer with a mock Converter must not be null", fromStringWithMock);
        assertEquals("CharBuffer content must still match when a Converter is supplied", "mock", fromStringWithMock.toString());
    }
}
