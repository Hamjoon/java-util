package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FastByteArrayInputStream_read_2_STest {

    @Test
    public void testRead() {
        // Prepare source data and stream
        byte[] source = new byte[] {0, 1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);

        // Destination buffer larger than needed
        byte[] dest = new byte[10];
        // Fill with a sentinel value to detect unwritten slots
        for (int i = 0; i < dest.length; i++) dest[i] = (byte) 0x7F;

        // 1. Normal read with offset and length
        int read = in.read(dest, 2, 4);
        assertEquals("Should read 4 bytes", 4, read);
        // Verify that bytes were copied to the correct positions
        assertArrayEquals("Bytes at offset 2..5 must match source[0..3]",
                new byte[] {0, 1, 2, 3},
                new byte[] {dest[2], dest[3], dest[4], dest[5]});
        // Ensure surrounding bytes are untouched
        assertThat(dest[0], is((byte) 0x7F));
        assertThat(dest[1], is((byte) 0x7F));
        assertThat(dest[6], is((byte) 0x7F));

        // 2. Read remaining bytes with a length larger than what is available
        read = in.read(dest, 0, 5);
        assertEquals("Only 2 bytes remain, should read 2", 2, read);
        assertArrayEquals("Bytes at offset 0..1 must match source[4..5]",
                new byte[] {4, 5},
                new byte[] {dest[0], dest[1]});

        // 3. End‑of‑stream should return -1
        read = in.read(dest, 0, 1);
        assertEquals("Stream exhausted, should return -1", -1, read);

        // 4. Illegal arguments – null buffer
        try {
            in.read(null, 0, 1);
            fail("Expected NullPointerException for null buffer");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. Illegal arguments – negative offset
        try {
            in.read(dest, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // 6. Illegal arguments – negative length
        try {
            in.read(dest, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // 7. Illegal arguments – offset+length exceeds buffer size
        try {
            in.read(dest, 8, 3);
            fail("Expected IndexOutOfBoundsException for offset+length > buffer length");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
