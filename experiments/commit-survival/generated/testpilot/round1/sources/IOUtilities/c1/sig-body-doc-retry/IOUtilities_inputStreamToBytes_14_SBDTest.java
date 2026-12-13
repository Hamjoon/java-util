package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 */
public class IOUtilities_inputStreamToBytes_14_SBDTest {

    /**
     * A simple InputStream that always throws an {@link IOException}
     * on any read operation. This guarantees that {@code IOUtilities.inputStreamToBytes}
     * will encounter an error immediately and return {@code null} without
     * entering an infinite loop.
     */
    private static final class FailingInputStream extends InputStream {
        @Override
        public int read() throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public int read(byte[] b) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            throw new IOException("forced failure");
        }
    }

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal case: a well‑behaved InputStream -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream good = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(good);
        assertArrayEquals("The byte array returned should match the input stream contents",
                expected, actual);

        // ----- Error case: InputStream that always throws IOException -----
        InputStream bad = new FailingInputStream();

        byte[] errorResult = IOUtilities.inputStreamToBytes(bad);
        assertNull("When an exception occurs the method should return null", errorResult);
    }
}
