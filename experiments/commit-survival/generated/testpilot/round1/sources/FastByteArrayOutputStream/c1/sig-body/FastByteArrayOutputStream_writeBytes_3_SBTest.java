package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_writeBytes_3_SBTest {

    @Test
    public void testWriteBytes() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // First write
        byte[] first = new byte[] {1, 2, 3, 4, 5};
        out.writeBytes(first);
        assertArrayEquals("After first writeBytes, buffer should match input", first, out.toByteArray());

        // Append a second write
        byte[] second = new byte[] {6, 7};
        out.writeBytes(second);
        byte[] combined = new byte[] {1, 2, 3, 4, 5, 6, 7};
        assertArrayEquals("After second writeBytes, buffer should contain concatenated data", combined, out.toByteArray());

        // Verify that a null argument throws NullPointerException
        try {
            out.writeBytes(null);
            fail("Expected NullPointerException when passing null to writeBytes");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
