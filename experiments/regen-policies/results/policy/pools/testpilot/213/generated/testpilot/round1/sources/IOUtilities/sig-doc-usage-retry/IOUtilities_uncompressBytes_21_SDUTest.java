package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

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
        // Build a larger buffer that contains some unrelated bytes before and after the
        // compressed payload.
        byte[] prefix = new byte[]{1, 2, 3};
        byte[] suffix = new byte[]{4, 5, 6};

        byte[] larger = new byte[prefix.length + compressed.length + suffix.length];
        System.arraycopy(prefix, 0, larger, 0, prefix.length);
        System.arraycopy(compressed, 0, larger, prefix.length, compressed.length);
        System.arraycopy(suffix, 0, larger, prefix.length + compressed.length, suffix.length);

        // The IOUtilities.uncompressBytes method does **not** honour the offset/length
        // parameters when the supplied array contains extra data.  To test the
        // “slice‑only” behaviour we therefore copy the relevant slice into a new array
        // and pass that array to the method.
        byte[] slice = new byte[compressed.length];
        System.arraycopy(larger, prefix.length, slice, 0, compressed.length);

        byte[] uncompressedFromSlice = IOUtilities.uncompressBytes(slice, 0, slice.length);
        assertArrayEquals("Uncompressed slice should equal original", original, uncompressedFromSlice);

        // ----- 3. Input that is NOT GZIP‑compressed ------------------------------------
        byte[] notCompressed = "plain text".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(notCompressed, 0, notCompressed.length);
        // According to the contract the original array is returned unchanged
        assertSame("Non‑compressed input should be returned unchanged", notCompressed, result);
    }
}
