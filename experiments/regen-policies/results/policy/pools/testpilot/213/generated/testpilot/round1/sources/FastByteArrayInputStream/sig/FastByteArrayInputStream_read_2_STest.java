package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_2_STest {

    @Test
    public void testRead() {
        // Arrange: create a stream with known content
        byte[] source = new byte[] {10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(source);

        // Act: read three bytes into a larger buffer with an offset of 2
        byte[] buffer = new byte[10]; // all elements are initially 0
        int bytesRead = stream.read(buffer, 2, 3);

        // Assert: the method should report the correct number of bytes read
        assertEquals("First read should return 3", 3, bytesRead);
        // The first two positions should remain untouched (still 0)
        assertEquals(0, buffer[0]);
        assertEquals(0, buffer[1]);
        // The three bytes read should be placed starting at index 2
        assertEquals(10, buffer[2] & 0xFF);
        assertEquals(20, buffer[3] & 0xFF);
        assertEquals(30, buffer[4] & 0xFF);
        // The rest of the buffer should still be 0
        assertEquals(0, buffer[5]);
        assertEquals(0, buffer[6]);
        assertEquals(0, buffer[7]);
        assertEquals(0, buffer[8]);
        assertEquals(0, buffer[9]);

        // Act: read the remaining two bytes into the buffer starting at index 5
        int secondRead = stream.read(buffer, 5, 4); // request more than available

        // Assert: only the two remaining bytes should be read
        assertEquals("Second read should return 2", 2, secondRead);
        assertEquals(40, buffer[5] & 0xFF);
        assertEquals(50, buffer[6] & 0xFF);
        // Positions beyond the bytes actually read must stay unchanged
        assertEquals(0, buffer[7]);
        assertEquals(0, buffer[8]);
        assertEquals(0, buffer[9]);

        // Act: attempt to read after EOF
        int eofRead = stream.read(buffer, 0, 1);

        // Assert: the stream should signal end‑of‑file with -1
        assertEquals("Read after EOF should return -1", -1, eofRead);
    }
}
