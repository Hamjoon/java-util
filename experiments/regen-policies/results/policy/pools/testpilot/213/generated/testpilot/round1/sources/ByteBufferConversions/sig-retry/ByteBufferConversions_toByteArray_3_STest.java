package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toByteArray_3_STest {

    @Test
    public void testToByteArray() {
        // ----- 1. ByteBuffer handling (no conversion required) -----
        byte[] sourceBytes = new byte[]{10, 20, 30};
        ByteBuffer buffer = ByteBuffer.wrap(sourceBytes);
        // a mock converter that must not be used for the ByteBuffer case
        Converter mockConverterForBuffer = mock(Converter.class);
        byte[] bufferResult = ByteBufferConversions.toByteArray(buffer, mockConverterForBuffer);
        // The bytes extracted from the ByteBuffer must match the original content
        assertArrayEquals("ByteBuffer should be converted to an identical byte[]", sourceBytes, bufferResult);
        // Ensure the converter was never invoked
        verifyNoInteractions(mockConverterForBuffer);

        // ----- 2. Fallback to Converter for unsupported types (e.g., String) -----
        String stringValue = "hello";
        byte[] expectedFromConverter = new byte[]{'h', 'e', 'l', 'l', 'o'};
        // a fresh mock for the conversion fallback
        Converter mockConverterForString = mock(Converter.class);
        when(mockConverterForString.convert(stringValue, byte[].class)).thenReturn(expectedFromConverter);

        byte[] fromString = ByteBufferConversions.toByteArray(stringValue, mockConverterForString);
        assertArrayEquals("String should be converted via the supplied Converter", expectedFromConverter, fromString);
        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverterForString, times(1)).convert(stringValue, byte[].class);
    }
}
