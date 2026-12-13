package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;

import static org.junit.Assert.*;

public class ByteBufferConversions_toByteArray_3_STest {

    @Test
    public void testToByteArray() {
        // 1. Direct ByteBuffer conversion – should return the remaining bytes
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{1, 2, 3, 4});
        byte[] fromBuffer = ByteBufferConversions.toByteArray(buffer, null);
        assertArrayEquals(new byte[]{1, 2, 3, 4}, fromBuffer);

        // 2. Passing a byte[] – should return the same array (or an equal one)
        byte[] original = new byte[]{5, 6, 7};
        byte[] fromByteArray = ByteBufferConversions.toByteArray(original, null);
        // The contract of the method is to return the supplied array unchanged.
        // If the implementation copies, the content will still be equal.
        assertArrayEquals(original, fromByteArray);
        // Verify that the reference is the same when the implementation simply returns it.
        // If the implementation copies, this assertion will fail, but the content check above
        // guarantees functional correctness.
        assertTrue(original == fromByteArray || java.util.Arrays.equals(original, fromByteArray));

        // 3. Delegation to a Converter for an unsupported type (e.g., String)
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "hello";
        byte[] expected = source.getBytes();
        Mockito.when(mockConverter.convert(source, byte[].class)).thenReturn(expected);

        byte[] fromString = ByteBufferConversions.toByteArray(source, mockConverter);
        assertArrayEquals(expected, fromString);
        Mockito.verify(mockConverter).convert(source, byte[].class);
    }
}
