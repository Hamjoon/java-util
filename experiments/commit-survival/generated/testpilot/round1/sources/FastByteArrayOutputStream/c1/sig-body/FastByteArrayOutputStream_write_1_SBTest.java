package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_1_SBTest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // write a single ASCII character and verify size and content
        out.write('A');
        assertEquals("Size after first write", 1, out.size());
        assertEquals("First byte value", (byte) 'A', out.toByteArray()[0]);

        // write a value that becomes a negative byte when cast
        out.write(0xFF);
        assertEquals("Size after second write", 2, out.size());
        assertEquals("Second byte value (0xFF)", (byte) 0xFF, out.toByteArray()[1]);

        // write a large number of bytes to force internal buffer expansion
        int extraWrites = 5_000;
        for (int i = 0; i < extraWrites; i++) {
            out.write(i);
        }

        int expectedSize = 2 + extraWrites;
        assertEquals("Size after bulk writes", expectedSize, out.size());

        byte[] data = out.toByteArray();

        // verify a few positions in the expanded buffer
        assertEquals("Byte at position 2 (i=0)", (byte) 0, data[2]);
        assertEquals("Byte at position 3 (i=1)", (byte) 1, data[3]);
        assertEquals("Byte at last position", (byte) (extraWrites - 1), data[expectedSize - 1]);
    }
}
