package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // ----- 1. ByteBuffer input (should be converted without using the Converter) -----
        ByteBuffer buffer = ByteBuffer.wrap("Hello".getBytes(StandardCharsets.UTF_8));
        Converter bufferConverter = mock(Converter.class); // not expected to be used
        String fromBuffer = ByteBufferConversions.toString(buffer, bufferConverter);
        assertEquals("Hello", fromBuffer);
        // verify that the mock Converter was never invoked for a ByteBuffer
        verifyZeroInteractions(bufferConverter);

        // ----- 2. byte[] input (should be converted without using the Converter) -----
        byte[] bytes = "World".getBytes(StandardCharsets.UTF_8);
        Converter bytesConverter = mock(Converter.class); // not expected to be used
        String fromBytes = ByteBufferConversions.toString(bytes, bytesConverter);
        assertEquals("World", fromBytes);
        verifyZeroInteractions(bytesConverter);

        // ----- 3. Non‑byte data (should delegate to the provided Converter) -----
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(12345), eq(String.class))).thenReturn("12345");

        String fromInteger = ByteBufferConversions.toString(12345, mockConverter);
        assertEquals("12345", fromInteger);
        // ensure the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(12345, String.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
