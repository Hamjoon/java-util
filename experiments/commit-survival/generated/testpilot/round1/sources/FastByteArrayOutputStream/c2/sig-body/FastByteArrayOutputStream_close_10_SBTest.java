package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_close_10_SBTest {

    @Test
    public void testClose() throws Exception {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write initial data
        byte[] first = new byte[] {1, 2, 3, 4, 5};
        baos.write(first);
        // Close the stream – should be a no‑op and not throw
        baos.close();

        // Write additional data after close – should still work
        byte[] second = new byte[] {6, 7, 8};
        baos.write(second);

        // Verify the combined content
        byte[] expected = new byte[] {1, 2, 3, 4, 5, 6, 7, 8};
        assertArrayEquals("Content after close should include both writes", expected, baos.toByteArray());

        // Calling close again must not throw
        baos.close();
    }
}
