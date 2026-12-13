package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteArrayConversions_toByteBuffer_2_STest {

    @Test
    public void testToByteBuffer() {
        // 1. Direct byte[] conversion – no Converter needed
        byte[] sourceBytes = new byte[]{10, 20, 30, 40};
        ByteBuffer bufFromBytes = ByteArrayConversions.toByteBuffer(sourceBytes, null);
        assertNotNull("ByteBuffer should not be null for byte[] input", bufFromBytes);
        assertEquals("ByteBuffer limit must match source length", sourceBytes.length, bufFromBytes.limit());
        byte[] extracted = new byte[bufFromBytes.remaining()];
        bufFromBytes.get(extracted);
        assertArrayEquals("ByteBuffer content must equal original byte[]", sourceBytes, extracted);

        // 2. Passing an existing ByteBuffer – should be returned unchanged
        ByteBuffer original = ByteBuffer.wrap(new byte[]{1, 2, 3});
        ByteBuffer returned = ByteArrayConversions.toByteBuffer(original, null);
        assertSame("When a ByteBuffer is supplied it must be returned unchanged", original, returned);

        // 3. Non‑byte[] input – Converter must be invoked and its result wrapped
        String stringInput = "hello";
        byte[] stringAsBytes = stringInput.getBytes(StandardCharsets.UTF_8);
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(stringInput, byte[].class)).thenReturn(stringAsBytes);

        ByteBuffer bufFromString = ByteArrayConversions.toByteBuffer(stringInput, mockConverter);
        assertNotNull("ByteBuffer should not be null for String input", bufFromString);
        assertEquals("ByteBuffer limit must match converted byte[] length", stringAsBytes.length, bufFromString.limit());
        byte[] fromString = new byte[bufFromString.remaining()];
        bufFromString.get(fromString);
        assertArrayEquals("ByteBuffer content must equal bytes produced by Converter", stringAsBytes, fromString);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringInput, byte[].class);

        // 4. Null input – should return null without invoking the converter
        ByteBuffer nullResult = ByteArrayConversions.toByteBuffer(null, mockConverter);
        assertNull("Null input must yield null result", nullResult);
        // No additional interactions with the mock beyond the earlier call
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
