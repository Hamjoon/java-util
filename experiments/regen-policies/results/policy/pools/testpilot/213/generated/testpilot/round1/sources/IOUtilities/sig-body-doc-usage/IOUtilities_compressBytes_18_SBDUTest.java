package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_SBDUTest {

    @Test
    public void testCompressBytes() {
        // Arrange: a non‑trivial byte array
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        assertNotNull("Original data must not be null", original);
        assertTrue("Original data must contain bytes", original.length > 0);

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compression produced a non‑null, non‑empty result
        assertNotNull("Compressed data should not be null", compressed);
        assertTrue("Compressed data should be smaller or at least non‑empty", compressed.length > 0);
        // GZIP adds header/footer, so compressed length may be larger for very small inputs;
        // we only require that it is not identical to the original (i.e., compression took place)
        assertFalse("Compressed data should differ from original", java.util.Arrays.equals(original, compressed));

        // Act: uncompress the data back to its original form
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Assert: the uncompressed data matches the original byte‑by‑byte
        assertArrayEquals("Uncompressed data must equal the original", original, uncompressed);
    }
}
