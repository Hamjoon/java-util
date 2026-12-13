package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_2_STest {

    @Test
    public void testRead() {
        // Prepare source data
        byte[] source = new byte[10];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) i;
        }

        // Create the stream
        FastByteArrayInputStream in = new FastByteArrayInputStream(source);

        // 1. Normal read with offset and length
        byte[] buf = new byte[5]; // all elements default to 0
        int read = in.read(buf, 1, 3);
        assertEquals("Should read 3 bytes", 3, read);
        // Expected buffer content: [0, 0, 1, 2, 0]
        assertArrayEquals("Buffer content after first read is incorrect",
                new byte[]{0, 0, 1, 2, 0}, buf);

        // 2. Read the remaining bytes (should be 7 bytes left)
        byte[] buf2 = new byte[10];
        read = in.read(buf2, 0, 10);
        assertEquals("Should read the remaining 7 bytes", 7, read);
        byte[] expectedRemaining = new byte[7];
        for (int i = 0; i < expectedRemaining.length; i++) {
            expectedRemaining[i] = (byte) (i + 3); // source[3]..source[9]
        }
        byte[] actualRemaining = new byte[7];
        System.arraycopy(buf2, 0, actualRemaining, 0, 7);
        assertArrayEquals("Remaining bytes are incorrect", expectedRemaining, actualRemaining);

        // 3. End‑of‑stream should return -1
        read = in.read(buf2, 0, 1);
        assertEquals("Reading after EOF should return -1", -1, read);

        // 4. Invalid arguments – null buffer
        try {
            in.read(null, 0, 1);
            fail("Expected NullPointerException for null buffer");
        } catch (NullPointerException ignored) {
        }

        // 5. Invalid arguments – negative offset
        try {
            in.read(buf, -1, 1);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // 6. Invalid arguments – negative length
        try {
            in.read(buf, 0, -1);
            fail("Expected IndexOutOfBoundsException for negative length");
        } catch (IndexOutOfBoundsException ignored) {
        }

        // 7. Invalid arguments – offset + length exceeds buffer size
        try {
            in.read(buf, 4, 2); // 4 + 2 > buf.length (5)
            fail("Expected IndexOutOfBoundsException for offset+length exceeding buffer size");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
