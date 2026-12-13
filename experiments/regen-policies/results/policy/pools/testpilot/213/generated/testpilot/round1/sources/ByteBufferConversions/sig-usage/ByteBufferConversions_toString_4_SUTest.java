package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toString_4_SUTest {

    @Test
    public void testToString() {
        // 1. null input should return null (no converter needed)
        assertNull(ByteBufferConversions.toString(null, null));

        // 2. CharSequence (String) should be returned unchanged
        String original = "hello world";
        assertEquals(original, ByteBufferConversions.toString(original, null));

        // 3. byte[] should be converted to a UTF‑8 String
        byte[] bytes = "byte array".getBytes(StandardCharsets.UTF_8);
        assertEquals("byte array", ByteBufferConversions.toString(bytes, null));

        // 4. ByteBuffer conversion using a mock Converter
        ByteBuffer buffer = ByteBuffer.wrap("byte buffer".getBytes(StandardCharsets.UTF_8));
        Converter mockConverter = Mockito.mock(Converter.class);
        // The ByteBufferConversions implementation is expected to ask the Converter
        // to turn the ByteBuffer into a byte[]; we stub that behaviour.
        Mockito.when(mockConverter.convert(Mockito.eq(buffer), Mockito.eq(byte[].class)))
               .thenReturn("byte buffer".getBytes(StandardCharsets.UTF_8));

        String result = ByteBufferConversions.toString(buffer, mockConverter);
        assertEquals("byte buffer", result);

        // Verify that the mock Converter was actually invoked with the expected arguments.
        Mockito.verify(mockConverter).convert(buffer, byte[].class);
    }
}
