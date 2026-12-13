package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class FastByteArrayInputStream_reset_6_SBTest {

    @Test
    public void testReset() throws IOException {
        // Prepare test data
        byte[] data = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // -----------------------------------------------------------------
        // 1. Verify that reset() returns to the previously set mark
        // -----------------------------------------------------------------
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Read first 5 bytes ("Hello")
        byte[] first = new byte[5];
        int read = in.read(first);
        assertEquals(5, read);
        assertArrayEquals("Hello".getBytes(StandardCharsets.UTF_8), first);

        // Set a mark at this position
        in.mark(0);

        // Read next 5 bytes ("World")
        byte[] second = new byte[5];
        read = in.read(second);
        assertEquals(5, read);
        assertArrayEquals("World".getBytes(StandardCharsets.UTF_8), second);

        // Reset to the previously set mark (should point to "World")
        in.reset();

        // Read again after reset – should get "World" again
        byte[] afterReset = new byte[5];
        read = in.read(afterReset);
        assertEquals(5, read);
        assertArrayEquals("World".getBytes(StandardCharsets.UTF_8), afterReset);

        // -----------------------------------------------------------------
        // 2. Verify that reset() without an explicit prior mark returns to start
        // -----------------------------------------------------------------
        FastByteArrayInputStream in2 = new FastByteArrayInputStream(data);

        // Skip first 3 bytes ("Hel")
        in2.read(new byte[3]);

        // Reset (no explicit mark was set – default mark is 0)
        in2.reset();

        // Read the whole content after reset
        byte[] all = new byte[data.length];
        int total = 0;
        int n;
        while ((n = in2.read(all, total, all.length - total)) != -1) {
            total += n;
        }
        assertEquals(data.length, total);
        assertArrayEquals(data, all);

        // Clean up
        in.close();
        in2.close();
    }
}
