package com.cedarsoftware.util.convert;

// com.cedarsoftware.util.convert.ByteBufferConversions
// static StringBuffer toStringBuffer(Object from, Converter converter)

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class ByteBufferConversions_toStringBuffer_6_STest {

    @Test
    public void testToStringBuffer() {
        // ----- 1. Direct String input via ByteBuffer (no converter usage) -----
        String srcString = "hello world";
        ByteBuffer stringAsBuffer = ByteBuffer.wrap(srcString.getBytes(StandardCharsets.UTF_8));
        StringBuffer sbFromString = ByteBufferConversions.toStringBuffer(stringAsBuffer, null);
        assertNotNull("String (as ByteBuffer) input should produce a non‑null StringBuffer", sbFromString);
        assertEquals("String content must be preserved", srcString, sbFromString.toString());

        // ----- 2. Byte array input (converted using default charset) -----
        byte[] byteArray = new byte[] { 'J', 'U', 'N', 'I', 'T' };
        StringBuffer sbFromBytes = ByteBufferConversions.toStringBuffer(byteArray, null);
        assertNotNull("byte[] input should produce a non‑null StringBuffer", sbFromBytes);
        assertEquals("Byte array must be converted to the same characters", "JUNIT", sbFromBytes.toString());

        // ----- 3. ByteBuffer input (remaining bytes are converted) -----
        ByteBuffer byteBuffer = ByteBuffer.wrap(new byte[] { 'B', 'u', 'f', 'f' });
        StringBuffer sbFromByteBuffer = ByteBufferConversions.toStringBuffer(byteBuffer, null);
        assertNotNull("ByteBuffer input should produce a non‑null StringBuffer", sbFromByteBuffer);
        assertEquals("ByteBuffer must be converted to the same characters", "Buff", sbFromByteBuffer.toString());

        // ----- 4. Non‑String, non‑byte type – uses Converter -----
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer srcInt = 42;
        // Simulate conversion of Integer -> String via the mock
        Mockito.when(mockConverter.convert(srcInt, String.class)).thenReturn("converted-42");

        StringBuffer sbFromInt = ByteBufferConversions.toStringBuffer(srcInt, mockConverter);
        assertNotNull("Integer input should produce a non‑null StringBuffer via Converter", sbFromInt);
        assertEquals("Converter result must be used", "converted-42", sbFromInt.toString());

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(srcInt, String.class);

        // ----- 5. Null input should return null (no conversion attempted) -----
        StringBuffer sbFromNull = ByteBufferConversions.toStringBuffer(null, mockConverter);
        assertNull("Null input must result in null output", sbFromNull);
        // Ensure the converter was not invoked for the null case
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
