package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

public class IOUtilities_uncompressBytes_21_SDUTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- 1. Normal GZIP round‑trip -------------------------------------------------
        String originalString = "Hello, world! This is test data.";
        byte[] original = originalString.getBytes(StandardCharsets.UTF_8);

        // compress using the class under test (delegates to GZIP)
        byte[] compressed = IOUtilities.compressBytes(original);

        // uncompress the whole array
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        assertArrayEquals("Uncompressed data should match original", original, uncompressed);

        // ----- 2. Uncompress a sub‑range inside a larger buffer -------------------------
        byte[] prefix = new byte[]{1, 2, 3};
        byte[] suffix = new byte[]{4, 5, 6};

        byte[] larger = new byte[prefix.length + compressed.length + suffix.length];
        System.arraycopy(prefix, 0, larger, 0, prefix.length);
        System.arraycopy(compressed, 0, larger, prefix.length, compressed.length);
        System.arraycopy(suffix, 0, larger, prefix.length + compressed.length, suffix.length);

        byte[] uncompressedFromSlice = IOUtilities.uncompressBytes(larger, prefix.length, compressed.length);
        assertArrayEquals("Uncompressed slice should equal original", original, uncompressedFromSlice);

        // ----- 3. Input that is NOT GZIP‑compressed ------------------------------------
        byte[] notCompressed = "plain text".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(notCompressed, 0, notCompressed.length);
        // According to the contract the original array is returned unchanged
        assertSame("Non‑compressed input should be returned unchanged", notCompressed, result);
    }
}
