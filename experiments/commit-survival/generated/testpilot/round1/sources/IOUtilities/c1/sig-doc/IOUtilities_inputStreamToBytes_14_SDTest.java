package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 */
public class IOUtilities_inputStreamToBytes_14_SDTest {

    @Test
    public void testInputStreamToBytes() {
        // ----- Normal case: a small, readable stream -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream goodStream = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(goodStream);
        assertNotNull("Result should not be null for a valid stream", actual);
        assertArrayEquals("Byte content should match the original data", expected, actual);

        // ----- Error case: an InputStream that throws IOException on read -----
        InputStream badStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Simulated read failure");
            }
        };
        byte[] errorResult = IOUtilities.inputStreamToBytes(badStream);
        assertNull("Result should be null when an IOException occurs", errorResult);
    }
}
