package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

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
        byte[] wrapper = new byte[compressed.length + 10];
        int offset = 5;
        System.arraycopy(compressed, 0, wrapper, offset, compressed.length);
        byte[] uncompressedOffset = IOUtilities.uncompressBytes(wrapper, offset, compressed.length);
        assertArrayEquals("Uncompressed data with offset should match original", original, uncompressedOffset);

        // ----- 2. Non‑GZIP data (method should return the original array unchanged) -----
        byte[] plain = "plain data".getBytes(StandardCharsets.UTF_8);
        byte[] resultPlain = IOUtilities.uncompressBytes(plain, 0, plain.length);
        assertSame("Non‑gzip input should be returned unchanged (same instance)", plain, resultPlain);

        // c) Non‑gzip data with offset – still returns the whole array passed in
        byte[] wrapperPlain = new byte[plain.length + 4];
        int plainOffset = 2;
        System.arraycopy(plain, 0, wrapperPlain, plainOffset, plain.length);
        byte[] resultPlainOffset = IOUtilities.uncompressBytes(wrapperPlain, plainOffset, plain.length);
        assertSame("Non‑gzip input with offset should return the original wrapper array", wrapperPlain, resultPlainOffset);
    }
}
