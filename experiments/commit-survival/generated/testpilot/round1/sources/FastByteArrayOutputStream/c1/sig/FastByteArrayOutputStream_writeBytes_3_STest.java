package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_writeBytes_3_STest {

    @Test
    public void testWriteBytes() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Write a first non‑empty array and verify the content.
        byte[] first = new byte[] {1, 2, 3, 4, 5};
        out.writeBytes(first);
        assertArrayEquals("After first writeBytes the buffer should contain exactly the first array",
                first, out.toByteArray());

        // Write a second array and verify that the buffer now contains the concatenation.
        byte[] second = new byte[] {10, 20, 30};
        out.writeBytes(second);
        byte[] expected = new byte[first.length + second.length];
        System.arraycopy(first, 0, expected, 0, first.length);
        System.arraycopy(second, 0, expected, first.length, second.length);
        assertArrayEquals("After second writeBytes the buffer should contain first+second",
                expected, out.toByteArray());

        // Writing an empty array must leave the buffer unchanged.
        out.writeBytes(new byte[0]);
        assertArrayEquals("Writing an empty array must not modify the buffer",
                expected, out.toByteArray());

        // A null argument should result in a NullPointerException (as per typical contract).
        try {
            out.writeBytes(null);
            fail("Expected NullPointerException when passing null to writeBytes");
        } catch (NullPointerException ignored) {
            // Expected exception.
        }
    }
}
