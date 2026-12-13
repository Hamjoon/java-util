package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FastByteArrayInputStream_available_4_SBTest {

    @Test
    public void testAvailable() throws Exception {
        // Normal non‑empty array
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Initially all bytes are available
        assertThat(in.available(), Matchers.is(6));

        // Read one byte and verify the count decreases
        int first = in.read();
        assertEquals(0, first);
        assertThat(in.available(), Matchers.is(5));

        // Mark the current position, read two more bytes and check availability
        in.mark(10);
        byte[] buf = new byte[2];
        int readCount = in.read(buf);
        assertEquals(2, readCount);
        assertThat(in.available(), Matchers.is(3));

        // Reset to the mark and ensure the available count returns to the state at the mark
        in.reset();
        assertThat(in.available(), Matchers.is(5));

        // Consume the rest of the stream
        while (in.read() != -1) {
            // no‑op
        }
        assertThat(in.available(), Matchers.is(0));

        // Edge case: empty array should report zero available bytes
        FastByteArrayInputStream empty = new FastByteArrayInputStream(new byte[0]);
        assertThat(empty.available(), Matchers.is(0));
    }
}
