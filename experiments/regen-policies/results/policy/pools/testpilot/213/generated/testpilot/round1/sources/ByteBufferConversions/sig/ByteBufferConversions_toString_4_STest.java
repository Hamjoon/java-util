package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that simply returns a fixed string for any conversion to String
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("converted");

        // 1. Convert a ByteBuffer containing UTF‑8 bytes
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(helloBytes);

        String fromBuffer = ByteBufferConversions.toString(buffer, mockConverter);
        assertEquals("converted", fromBuffer);

        // Verify that the converter was called with the exact byte[] extracted from the buffer
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockConverter).convert(captor.capture(), Mockito.eq(String.class));
        assertTrue("Argument passed to converter should be a byte[]", captor.getValue() instanceof byte[]);
        assertArrayEquals("Byte array passed to converter must match original data",
                helloBytes, (byte[]) captor.getValue());

        // 2. Convert a raw byte[] directly
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenReturn("converted");

        String fromArray = ByteBufferConversions.toString(helloBytes, mockConverter);
        assertEquals("converted", fromArray);

        // Verify that the same byte[] instance (or an equal copy) is supplied to the converter
        Mockito.verify(mockConverter).convert(captor.capture(), Mockito.eq(String.class));
        assertTrue("Argument passed to converter should be a byte[]", captor.getValue() instanceof byte[]);
        assertArrayEquals("Byte array passed to converter must match original data",
                helloBytes, (byte[]) captor.getValue());

        // 3. Null input should yield null without invoking the converter
        Mockito.reset(mockConverter);
        assertNull(ByteBufferConversions.toString(null, mockConverter));
        Mockito.verifyNoInteractions(mockConverter);
    }
}
