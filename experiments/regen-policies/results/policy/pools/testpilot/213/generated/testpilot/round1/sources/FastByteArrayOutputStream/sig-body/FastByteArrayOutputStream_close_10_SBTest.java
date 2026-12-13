package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_close_10_SBTest {

    @Test
    public void testClose() throws Exception {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write initial data
        byte[] firstChunk = new byte[] {1, 2, 3, 4, 5};
        baos.write(firstChunk);
        assertArrayEquals(firstChunk, baos.toByteArray());

        // Call close – should do nothing and not throw
        baos.close();

        // Write additional data after close
        byte[] secondChunk = new byte[] {6, 7, 8};
        baos.write(secondChunk);

        // Verify the combined content
        byte[] expected = new byte[] {1, 2, 3, 4, 5, 6, 7, 8};
        assertArrayEquals(expected, baos.toByteArray());

        // Close again – still should be a no‑op
        baos.close();

        // Ensure the content is unchanged after the second close
        assertArrayEquals(expected, baos.toByteArray());
    }
}
