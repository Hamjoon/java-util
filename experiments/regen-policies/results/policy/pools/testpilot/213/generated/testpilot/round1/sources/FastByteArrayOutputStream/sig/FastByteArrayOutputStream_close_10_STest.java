package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests for {@link FastByteArrayOutputStream#close()}.
 */
public class FastByteArrayOutputStream_close_10_STest {

    @Test
    public void testClose() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write initial bytes
        byte[] first = {1, 2, 3};
        baos.write(first);

        // Close should be a no‑op and must not throw
        baos.close();

        // After close we should still be able to write more data
        byte[] second = {4, 5};
        baos.write(second);

        // Verify the combined content
        byte[] expected = {1, 2, 3, 4, 5};
        assertArrayEquals("Content after close should include both writes", expected, baos.toByteArray());

        // Verify size matches expected length
        assertEquals("Size should match number of written bytes", expected.length, baos.size());
    }
}
