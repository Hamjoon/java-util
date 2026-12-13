package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_close_10_SBUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: create a FastByteArrayOutputStream and write initial data
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] firstChunk = "first".getBytes(StandardCharsets.UTF_8);
        baos.write(firstChunk);

        // Act: close the stream (should be a no‑op) and then write more data
        baos.close(); // should not throw and should not affect the internal buffer
        byte[] secondChunk = "second".getBytes(StandardCharsets.UTF_8);
        baos.write(secondChunk);

        // Assert: the combined content is as expected and no exception was thrown
        byte[] expected = "firstsecond".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Content after close should match the concatenated writes", expected, baos.toByteArray());

        // Also verify that calling close again does not cause any problem
        baos.close(); // second close – still a no‑op
    }
}
