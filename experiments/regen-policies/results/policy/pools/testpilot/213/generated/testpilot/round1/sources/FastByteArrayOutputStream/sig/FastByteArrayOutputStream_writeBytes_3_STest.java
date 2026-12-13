package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_writeBytes_3_STest {

    @Test
    public void testWriteBytes() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Write a small array and verify content
        byte[] first = new byte[]{1, 2, 3};
        out.writeBytes(first);
        assertArrayEquals("After first writeBytes", first, out.toByteArray());

        // Write a larger array to force buffer growth and verify combined content
        byte[] second = new byte[100];
        for (int i = 0; i < second.length; i++) {
            second[i] = (byte) (i % 128);
        }
        out.writeBytes(second);

        byte[] expected = new byte[first.length + second.length];
        System.arraycopy(first, 0, expected, 0, first.length);
        System.arraycopy(second, 0, expected, first.length, second.length);
        assertArrayEquals("After second writeBytes (buffer growth)", expected, out.toByteArray());

        // Write an empty array – the content should stay unchanged
        out.writeBytes(new byte[0]);
        assertArrayEquals("After writing empty array", expected, out.toByteArray());

        // Verify that a null argument results in a NullPointerException
        try {
            out.writeBytes(null);
            fail("Expected NullPointerException when passing null to writeBytes");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
