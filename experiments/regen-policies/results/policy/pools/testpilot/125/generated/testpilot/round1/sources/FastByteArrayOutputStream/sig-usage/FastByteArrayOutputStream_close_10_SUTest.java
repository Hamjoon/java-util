package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_close_10_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange – create a stream and write some data
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] input = "TestData".getBytes(StandardCharsets.UTF_8);
        baos.write(input);

        // Act – close the stream (should be a no‑op and not throw)
        baos.close();

        // Assert – the data written before close is still available
        byte[] afterClose = baos.toByteArray();
        assertArrayEquals("Data must remain unchanged after close()", input, afterClose);

        // Act – close again to verify idempotence
        baos.close(); // must not throw

        // Act – write after close; FastByteArrayOutputStream behaves like ByteArrayOutputStream,
        // so writing after close should be allowed and not throw IOException
        try {
            baos.write((byte) 'X');
        } catch (IOException e) {
            fail("Writing after close should not throw IOException");
        }

        // Assert – the newly written byte is present at the end of the buffer
        byte[] finalContent = baos.toByteArray();
        assertEquals("Length should increase by one after write post‑close",
                     input.length + 1, finalContent.length);
        assertEquals("Last byte should be the one written after close",
                     (byte) 'X', finalContent[finalContent.length - 1]);
    }
}
