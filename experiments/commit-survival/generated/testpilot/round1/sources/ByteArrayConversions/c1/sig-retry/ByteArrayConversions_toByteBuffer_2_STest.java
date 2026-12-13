package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ByteArrayConversions_toByteBuffer_2_STest {

    @Test
    public void testToByteBuffer() {
        // --------------------------------------------------------------------
        // Scenario 1 – a raw byte[] should be wrapped directly, no Converter use
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        byte[] raw = new byte[]{10, 20, 30};
        ByteBuffer bufFromBytes = ByteArrayConversions.toByteBuffer(raw, mockConverter);
        assertNotNull(bufFromBytes);
        assertArrayEquals(raw, remainingBytes(bufFromBytes));
        // no interaction with the mock
        Mockito.verifyNoInteractions(mockConverter);

        // --------------------------------------------------------------------
        // Scenario 2 – a String should be converted using StringUtilities,
        //               still without invoking the Converter
        // --------------------------------------------------------------------
        String text = "hello world";
        ByteBuffer bufFromString = ByteArrayConversions.toByteBuffer(text, mockConverter);
        assertNotNull(bufFromString);
        // StringUtilities.getBytes now requires a charset name
        byte[] expectedStringBytes = StringUtilities.getBytes(text, "UTF-8");
        assertArrayEquals(expectedStringBytes, remainingBytes(bufFromString));
        // still no interaction with the mock
        Mockito.verifyNoInteractions(mockConverter);

        // --------------------------------------------------------------------
        // Scenario 3 – an unsupported type (e.g., Integer) should delegate to
        //               the supplied Converter, and the resulting ByteBuffer
        //               must contain the bytes returned by the mock.
        // --------------------------------------------------------------------
        Mockito.reset(mockConverter); // clear previous interaction history
        Integer number = 42;
        byte[] numberBytes = new byte[]{4, 2};
        Mockito.when(mockConverter.convert(number, byte[].class)).thenReturn(numberBytes);

        ByteBuffer bufFromInteger = ByteArrayConversions.toByteBuffer(number, mockConverter);
        assertNotNull(bufFromInteger);
        assertArrayEquals(numberBytes, remainingBytes(bufFromInteger));
        // verify that the converter was called exactly once with the expected args
        Mockito.verify(mockConverter, Mockito.times(1)).convert(number, byte[].class);
    }

    /**
     * Helper that returns a fresh byte[] containing the remaining bytes of the supplied buffer.
     * The buffer's position is left unchanged.
     */
    private static byte[] remainingBytes(ByteBuffer buffer) {
        ByteBuffer dup = buffer.duplicate(); // duplicate to avoid mutating the original
        byte[] bytes = new byte[dup.remaining()];
        dup.get(bytes);
        return bytes;
    }
}
