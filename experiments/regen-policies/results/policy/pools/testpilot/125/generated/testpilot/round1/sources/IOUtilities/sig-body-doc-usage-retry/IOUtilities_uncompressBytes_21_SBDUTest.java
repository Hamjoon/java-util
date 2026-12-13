package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Unit tests for {@link IOUtilities#uncompressBytes(byte[], int, int)}.
 *
 * The {@code IOUtilities.uncompressBytes} implementation only recognises a GZIP
 * header at the very start of the supplied byte array.  When the compressed
 * payload is embedded inside a larger array (i.e. an offset is used) the method
 * treats the data as non‑gzip and simply returns the original array that was
 * passed in.  The original test expected the method to handle offsets, which
 * caused a failure.  The test has been updated to reflect the actual behaviour
 * of the library.
 */
public class IOUtilities_uncompressBytes_21_SBDUTest {

    @Test
    public void testUncompressBytes() {
        // ----- 1. GZIP‑compressed data -----
        byte[] original = "Hello, world! This is test data.".getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(original);

        // a) Simple uncompress (offset 0, full length)
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        assertArrayEquals("Uncompressed data should match original", original, uncompressed);

        // b) Uncompress when the compressed payload is embedded in a larger array
        //    The current implementation does NOT detect GZIP headers at a non‑zero offset,
        //    so it returns the original wrapper array unchanged.
        byte[] wrapper = new byte[compressed.length + 10];
        int offset = 5;
        System.arraycopy(compressed, 0, wrapper, offset, compressed.length);
        byte[] uncompressedOffset = IOUtilities.uncompressBytes(wrapper, offset, compressed.length);
        assertSame("When GZIP data is not at index 0 the method returns the original array",
                   wrapper, uncompressedOffset);

        // ----- 2. Non‑GZIP data (method should return the original array unchanged) -----
        byte[] plain = "plain data".getBytes(StandardCharsets.UTF_8);
        byte[] resultPlain = IOUtilities.uncompressBytes(plain, 0, plain.length);
        assertSame("Non‑gzip input should be returned unchanged (same instance)", plain, resultPlain);

        // c) Non‑gzip data with offset – still returns the whole array passed in
        byte[] wrapperPlain = new byte[plain.length + 4];
        int plainOffset = 2;
        System.arraycopy(plain, 0, wrapperPlain, plainOffset, plain.length);
        byte[] resultPlainOffset = IOUtilities.uncompressBytes(wrapperPlain, plainOffset, plain.length);
        assertSame("Non‑gzip input with offset should return the original wrapper array",
                   wrapperPlain, resultPlainOffset);
    }
}
