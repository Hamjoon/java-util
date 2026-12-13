package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

public class FastByteArrayInputStream_available_4_SBTest {

    @Test
    public void testAvailable() throws IOException {
        // 1. Verify that a newly created stream reports the full length as available.
        byte[] data = {10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        assertEquals("Initial available bytes should equal array length", data.length, stream.available());

        // 2. Read a single byte and verify the available count decreases by one.
        int firstByte = stream.read();
        assertEquals("First byte read should match the first array element", 10, firstByte);
        assertEquals("Available should decrease by one after a single read", data.length - 1, stream.available());

        // 3. Read a bulk of bytes and verify the available count reflects the remaining bytes.
        byte[] buffer = new byte[2];
        int bytesRead = stream.read(buffer);
        assertEquals("Should read two bytes into the buffer", 2, bytesRead);
        assertArrayEquals("Buffer content should match the next two bytes", new byte[]{20, 30}, buffer);
        assertEquals("Available should now be length - 3", data.length - 3, stream.available());

        // 4. Skip one byte and verify the available count decreases accordingly.
        long skipped = stream.skip(1);
        assertEquals("Should skip exactly one byte", 1, skipped);
        assertEquals("Available should now be length - 4", data.length - 4, stream.available());

        // 5. Read the final byte and ensure available becomes zero.
        int lastByte = stream.read();
        assertEquals("Last byte read should match the final array element", 50, lastByte);
        assertEquals("Available should be zero after reading the last byte", 0, stream.available());

        // 6. Attempt to read past the end of the stream; should return -1 and keep available at zero.
        int eof = stream.read();
        assertEquals("Reading past the end should return -1", -1, eof);
        assertEquals("Available must remain zero after EOF", 0, stream.available());

        // 7. Verify behavior with an empty array.
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        assertEquals("Empty stream should report zero available bytes", 0, emptyStream.available());
        assertEquals("Reading from empty stream should return -1", -1, emptyStream.read());
    }
}
