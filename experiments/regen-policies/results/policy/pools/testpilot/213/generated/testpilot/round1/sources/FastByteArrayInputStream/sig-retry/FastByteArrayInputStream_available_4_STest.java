package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_available_4_STest {

    @Test
    public void testAvailable() throws IOException {
        // Prepare a known byte array
        byte[] data = new byte[] {10, 20, 30, 40, 50};

        // Create the FastByteArrayInputStream
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Initially, all bytes are available
        assertEquals("Initial available bytes should equal array length", data.length, stream.available());

        // Read a single byte and verify the available count decreases by one
        int first = stream.read();
        assertEquals("First byte read should match the first array element", 10, first);
        assertEquals("Available bytes should decrease by one after a single read", data.length - 1, stream.available());

        // Read two more bytes into a buffer
        byte[] buffer = new byte[2];
        int bytesRead = stream.read(buffer);
        assertEquals("Should read exactly two bytes into the buffer", 2, bytesRead);
        assertArrayEquals("Buffer content should match the next two bytes", new byte[] {20, 30}, buffer);
        assertEquals("Available bytes should now be length - 3", data.length - 3, stream.available());

        // Read the remaining bytes using the overloaded read method
        bytesRead = stream.read(buffer, 0, 2);
        assertEquals("Should read the last two bytes", 2, bytesRead);
        assertArrayEquals("Buffer should now contain the last two bytes", new byte[] {40, 50}, buffer);
        assertEquals("All bytes have been consumed, available should be zero", 0, stream.available());

        // Subsequent reads should return -1 and available should stay at zero
        assertEquals("Reading past the end should return -1", -1, stream.read());
        assertEquals("Available should remain zero after EOF", 0, stream.available());
    }
}
