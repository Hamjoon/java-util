package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[])}.
 */
public class IOUtilities_uncompressBytes_20_SBDUTest {

    @Test
    public void testUncompressBytes() {
        // ----- 1. Verify that a GZIP‑compressed array is correctly uncompressed -----
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(original);

        // The compressed representation should be different in size (and content)
        assertNotEquals("Compressed data should have a different length than the original",
                original.length, compressed.length);

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data must match the original payload", original, uncompressed);

        // ----- 2. Verify that a non‑compressed array is returned unchanged -----
        byte[] notCompressed = "Just a plain string".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(notCompressed);

        // The implementation is documented to return the original array unchanged,
        // so we expect the same instance (and, of course, the same content).
        assertSame("Non‑compressed input should be returned unchanged (same instance)",
                notCompressed, result);
        assertArrayEquals("Content of the returned array must equal the input", notCompressed, result);

        // ----- 3. Verify behavior with an empty array -----
        byte[] empty = new byte[0];
        byte[] emptyResult = IOUtilities.uncompressBytes(empty);
        assertSame("Empty array should be returned unchanged (same instance)", empty, emptyResult);
        assertArrayEquals("Empty array content must remain unchanged", empty, emptyResult);
    }
}
