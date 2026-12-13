package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class ByteBufferConversions_toByteArray_3_STest {

    @Test
    public void testToByteArray() {
        // 1. ByteBuffer input – should be converted to a byte[] containing the same bytes
        byte[] bufferBytes = new byte[] { 1, 2, 3, 4 };
        ByteBuffer byteBuffer = ByteBuffer.wrap(bufferBytes);
        byte[] resultFromBuffer = ByteBufferConversions.toByteArray(byteBuffer, null);
        assertArrayEquals("ByteBuffer should be converted to identical byte array", bufferBytes, resultFromBuffer);

        // 2. Direct byte[] input – should be returned unchanged (or at least equal)
        byte[] directBytes = new byte[] { 5, 6, 7 };
        byte[] resultFromDirect = ByteBufferConversions.toByteArray(directBytes, null);
        assertArrayEquals("Direct byte[] should be returned unchanged", directBytes, resultFromDirect);

        // 3. Non‑byte[]/ByteBuffer input – should delegate to the provided Converter
        String sourceString = "hello";
        byte[] expectedStringBytes = sourceString.getBytes(StandardCharsets.UTF_8);
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(sourceString, byte[].class)).thenReturn(expectedStringBytes);

        byte[] resultFromString = ByteBufferConversions.toByteArray(sourceString, mockConverter);
        assertArrayEquals("Converter should be used for String input", expectedStringBytes, resultFromString);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sourceString, byte[].class);
    }
}
