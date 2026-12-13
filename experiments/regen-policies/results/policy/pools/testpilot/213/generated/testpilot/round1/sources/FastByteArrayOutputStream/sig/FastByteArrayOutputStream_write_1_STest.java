package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FastByteArrayOutputStream#write(int)}.
 */
public class FastByteArrayOutputStream_write_1_STest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Write a single ASCII character and verify size and content.
        out.write('A'); // 0x41
        assertEquals("Size after one write", 1, out.size());
        assertArrayEquals("Content after one write", new byte[]{0x41}, out.toByteArray());

        // Write an int that has bits beyond the low‑order byte; only low 8 bits should be stored.
        out.write(0x1234); // low byte = 0x34
        assertEquals("Size after second write", 2, out.size());
        assertArrayEquals("Content after second write",
                new byte[]{0x41, 0x34},
                out.toByteArray());

        // Write a sequence that forces the internal buffer to grow.
        // FastByteArrayOutputStream starts with a modest buffer; writing 300 more bytes will trigger growth.
        for (int i = 0; i < 300; i++) {
            out.write(i);
        }

        // Expected size: 2 (previous) + 300 = 302
        assertEquals("Size after bulk write", 302, out.size());

        // Verify a few selected positions, especially the first, the last, and a middle value.
        byte[] data = out.toByteArray();
        assertThat("First byte still 'A'", data[0], Matchers.is((byte) 0x41));
        assertThat("Second byte is low byte of 0x1234", data[1], Matchers.is((byte) 0x34));
        assertThat("Byte at index 100 matches value 98 (since we started at 0 after the first two writes)",
                data[100], Matchers.is((byte) (98)));
        assertThat("Last byte matches value 299 & 0xFF", data[301], Matchers.is((byte) (299 & 0xFF)));
    }
}
