package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FastByteArrayOutputStream#toByteArray()}.
 */
public class FastByteArrayOutputStream_toByteArray_5_STest {

    @Test
    public void testToByteArray() {
        // Create a new stream and verify that an empty array is returned initially.
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] empty = stream.toByteArray();
        assertNotNull("toByteArray should never return null", empty);
        assertEquals("Empty stream should produce zero‑length array", 0, empty.length);

        // Write a known pattern of bytes.
        byte[] data = new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        stream.write(data, 0, data.length);

        // Retrieve the byte array and verify its contents.
        byte[] result = stream.toByteArray();
        assertArrayEquals("Returned array should match written data", data, result);

        // Modify the returned array and ensure the stream's internal buffer is not affected.
        result[0] = 99;
        byte[] afterModification = stream.toByteArray();
        assertEquals("Stream should still contain original first byte", 0, afterModification[0]);

        // Append more data and verify that toByteArray reflects the new state.
        byte[] more = new byte[] { 10, 11, 12 };
        stream.write(more, 0, more.length);
        byte[] combined = stream.toByteArray();
        byte[] expected = new byte[data.length + more.length];
        System.arraycopy(data, 0, expected, 0, data.length);
        System.arraycopy(more, 0, expected, data.length, more.length);
        assertArrayEquals("Combined array should contain both writes", expected, combined);
    }
}
