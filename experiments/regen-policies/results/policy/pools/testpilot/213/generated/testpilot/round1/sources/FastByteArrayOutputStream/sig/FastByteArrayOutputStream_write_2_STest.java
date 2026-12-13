package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_2_STest {

    @Test
    public void testWrite() throws Exception {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Prepare a source array with known values.
        byte[] src = new byte[10];
        for (int i = 0; i < src.length; i++) {
            src[i] = (byte) i;
        }

        // Normal write: write 5 bytes starting at offset 2 (values 2‑6).
        out.write(src, 2, 5);
        assertEquals("Size after normal write", 5, out.size());
        assertArrayEquals("Content after normal write",
                new byte[]{2, 3, 4, 5, 6},
                out.toByteArray());

        // Zero‑length write must leave the stream unchanged.
        int sizeBeforeZeroWrite = out.size();
        out.write(src, 0, 0);
        assertEquals("Size after zero‑length write", sizeBeforeZeroWrite, out.size());

        // Invalid arguments – negative offset.
        try {
            out.write(src, -1, 3);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // Invalid arguments – negative length.
        try {
            out.write(src, 2, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // Invalid arguments – offset + length exceeds array length.
        try {
            out.write(src, 8, 5);
            fail("Expected IndexOutOfBoundsException for offset+len beyond array");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // After the failed writes the stream must still contain the original data.
        assertEquals("Size after failed writes", sizeBeforeZeroWrite, out.size());
        assertArrayEquals("Content after failed writes",
                new byte[]{2, 3, 4, 5, 6},
                out.toByteArray());
    }
}
