package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link ByteBufferConversions#toByteArray(Object, Converter)}.
 */
public class ByteBufferConversions_toByteArray_3_SBTest {

    @Test
    public void testToByteArray() {
        // a mock Converter – the implementation of toByteArray does not use it
        // when the source object is already a ByteBuffer.
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Normal, non‑empty ByteBuffer – the returned array must contain the
        //    same bytes in the same order.
        // --------------------------------------------------------------------
        byte[] original = new byte[]{10, 20, 30, 40, 50};
        ByteBuffer buffer = ByteBuffer.wrap(original);
        byte[] result = ByteBufferConversions.toByteArray(buffer, mockConverter);
        assertArrayEquals("Byte array should be identical to the original buffer content",
                original, result);

        // --------------------------------------------------------------------
        // 2. Empty ByteBuffer – the method should return an empty byte array.
        // --------------------------------------------------------------------
        ByteBuffer emptyBuffer = ByteBuffer.allocate(0);
        byte[] emptyResult = ByteBufferConversions.toByteArray(emptyBuffer, mockConverter);
        assertThat("Result for an empty buffer must have length 0", emptyResult.length, is(0));

        // --------------------------------------------------------------------
        // 3. Null source – the method should also return an empty byte array.
        // --------------------------------------------------------------------
        byte[] nullResult = ByteBufferConversions.toByteArray(null, mockConverter);
        assertThat("Result for a null source must have length 0", nullResult.length, is(0));
    }
}
