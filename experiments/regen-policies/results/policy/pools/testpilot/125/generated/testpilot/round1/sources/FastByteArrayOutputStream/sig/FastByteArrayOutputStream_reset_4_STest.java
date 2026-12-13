package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_reset_4_STest {

    @Test
    public void testReset() throws IOException {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write initial data and verify
        byte[] data1 = "Hello".getBytes(StandardCharsets.UTF_8);
        baos.write(data1);
        assertEquals("Size after first write", data1.length, baos.size());
        assertArrayEquals("Content after first write", data1, baos.toByteArray());

        // Reset and verify that the stream is empty
        baos.reset();
        assertEquals("Size after reset", 0, baos.size());
        assertArrayEquals("Content after reset", new byte[0], baos.toByteArray());

        // Write new data after reset and verify again
        byte[] data2 = "World!".getBytes(StandardCharsets.UTF_8);
        baos.write(data2);
        assertEquals("Size after second write", data2.length, baos.size());
        assertArrayEquals("Content after second write", data2, baos.toByteArray());
    }
}
