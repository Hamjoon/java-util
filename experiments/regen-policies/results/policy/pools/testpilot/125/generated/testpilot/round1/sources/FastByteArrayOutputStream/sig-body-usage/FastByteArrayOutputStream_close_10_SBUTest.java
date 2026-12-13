package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

public class FastByteArrayOutputStream_close_10_SBUTest {

    @Test
    public void testClose() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write initial bytes
        byte[] first = new byte[] {1, 2, 3};
        baos.write(first);
        // Close – should be a no‑op and not throw
        baos.close();

        // Write additional bytes after close
        byte[] second = new byte[] {4, 5};
        baos.write(second);

        // Verify the combined content is as expected
        byte[] expected = new byte[] {1, 2, 3, 4, 5};
        assertArrayEquals("Content after close should include all written bytes", expected, baos.toByteArray());

        // Closing again must also be safe
        baos.close(); // should not throw
    }
}
