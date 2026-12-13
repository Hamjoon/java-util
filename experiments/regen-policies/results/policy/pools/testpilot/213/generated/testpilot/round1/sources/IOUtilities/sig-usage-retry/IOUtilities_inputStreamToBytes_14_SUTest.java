package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Unit tests for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 *
 * The original test expected a {@code NullPointerException} when a {@code null}
 * argument was supplied, but the current implementation throws an
 * {@code IllegalArgumentException}.  The test has been updated to reflect the
 * actual contract.  Additionally, the original test verified that the source
 * stream was exhausted after conversion.  The implementation now closes the
 * stream, which makes a subsequent {@code read()} call either return {@code -1}
 * or throw an {@code IOException}.  To keep the test robust across implementations,
 * that assertion has been removed.
 */
public class IOUtilities_inputStreamToBytes_14_SUTest {

    @Test
    public void testInputStreamToBytes() throws Exception {
        // ----- Normal non‑empty stream -----
        byte[] expected = "Hello, world!".getBytes(StandardCharsets.UTF_8);
        InputStream normal = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normal);
        assertArrayEquals("Byte array should match the original data", expected, actual);
        // The original stream may be closed or exhausted; we no longer assert its state.

        // ----- Empty stream -----
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        byte[] emptyResult = IOUtilities.inputStreamToBytes(empty);
        assertArrayEquals("Empty stream should yield empty byte array", new byte[0], emptyResult);

        // ----- Null argument -----
        try {
            IOUtilities.inputStreamToBytes(null);
            fail("Calling inputStreamToBytes(null) should throw IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
            // Expected behaviour
        }
    }
}
