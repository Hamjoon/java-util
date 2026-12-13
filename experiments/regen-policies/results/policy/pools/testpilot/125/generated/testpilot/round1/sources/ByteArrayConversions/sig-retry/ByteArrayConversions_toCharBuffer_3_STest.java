package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

public class ByteArrayConversions_toCharBuffer_3_STest {

    @Test
    public void testToCharBuffer() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that will be used for non‑byte input
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter API is convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(Mockito.eq("test"), Mockito.eq(CharBuffer.class)))
               .thenReturn(CharBuffer.wrap("mocked"));

        // ------------------------------------------------------------
        // 1. byte[] input – should be converted directly, without using the mock
        // ------------------------------------------------------------
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        CharBuffer fromBytes = ByteArrayConversions.toCharBuffer(helloBytes, mockConverter);
        assertNotNull("Resulting CharBuffer must not be null", fromBytes);
        assertEquals("hello", fromBytes.toString());

        // ------------------------------------------------------------
        // 2. Non‑byte input – should be delegated to the supplied Converter
        // ------------------------------------------------------------
        CharBuffer fromString = ByteArrayConversions.toCharBuffer("test", mockConverter);
        assertNotNull("Resulting CharBuffer must not be null", fromString);
        assertEquals("mocked", fromString.toString());

        // ------------------------------------------------------------
        // Verify interactions with the mock
        // ------------------------------------------------------------
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq("test"), Mockito.eq(CharBuffer.class));
        // No other calls (e.g., for the byte[] case) should have been made
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
