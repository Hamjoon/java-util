package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_reset_4_SBTest {

    @Test
    public void testReset() throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();

        // Write initial data
        byte[] first = "hello".getBytes("UTF-8");
        stream.write(first);
        assertEquals("Stream should contain 5 bytes after first write", 5, stream.size());
        assertArrayEquals("Content should match first write", first, stream.toByteArray());

        // Reset the stream
        stream.reset();
        assertEquals("Stream size should be 0 after reset", 0, stream.size());
        assertArrayEquals("Byte array should be empty after reset", new byte[0], stream.toByteArray());

        // Write new data after reset
        byte[] second = "world".getBytes("UTF-8");
        stream.write(second);
        assertEquals("Stream should contain 5 bytes after second write", 5, stream.size());
        assertArrayEquals("Content should match second write", second, stream.toByteArray());
    }
}
