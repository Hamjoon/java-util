package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;

public class FastByteArrayOutputStream_close_10_SBTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a new FastByteArrayOutputStream and write initial data
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] firstChunk = new byte[] {1, 2, 3, 4, 5};
        baos.write(firstChunk);

        // Act: close the stream (should be a no‑op) and then write more data
        baos.close(); // should not throw
        byte[] secondChunk = new byte[] {6, 7, 8, 9, 10};
        baos.write(secondChunk);

        // Assert: the stream still contains both chunks in order
        byte[] expected = new byte[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        assertArrayEquals("Data written before and after close should be retained", expected, baos.toByteArray());

        // Also verify that calling close again does not affect the data
        baos.close();
        assertArrayEquals("Repeated close should not modify data", expected, baos.toByteArray());
    }
}
