package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toByteArray_3_STest {

    @Test
    public void testToByteArray() {
        // ----- 1. Direct byte[] handling (no conversion required) -----
        byte[] sourceBytes = new byte[]{10, 20, 30};
        // a mock converter that would fail the test if it were invoked
        Converter mockConverter = mock(Converter.class);
        byte[] resultBytes = ByteBufferConversions.toByteArray(sourceBytes, mockConverter);
        // The method should return the same array instance (or an equal copy)
        assertTrue("Returned array should be the same instance for byte[] input", resultBytes == sourceBytes);
        // Ensure the converter was never used
        verifyNoInteractions(mockConverter);

        // ----- 2. ByteBuffer handling (no conversion required) -----
        ByteBuffer buffer = ByteBuffer.wrap(sourceBytes);
        byte[] bufferResult = ByteBufferConversions.toByteArray(buffer, mockConverter);
        // The bytes extracted from the ByteBuffer must match the original content
        assertArrayEquals("ByteBuffer should be converted to an identical byte[]", sourceBytes, bufferResult);
        // Still no interaction with the converter
        verifyNoInteractions(mockConverter);

        // ----- 3. Fallback to Converter for unsupported types (e.g., String) -----
        String stringValue = "hello";
        byte[] expectedFromConverter = new byte[]{'h', 'e', 'l', 'l', 'o'};
        // Configure the mock to return a known byte[] when asked to convert the String
        when(mockConverter.convert(stringValue, byte[].class)).thenReturn(expectedFromConverter);

        byte[] fromString = ByteBufferConversions.toByteArray(stringValue, mockConverter);
        assertArrayEquals("String should be converted via the supplied Converter", expectedFromConverter, fromString);
        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(stringValue, byte[].class);
    }
}
