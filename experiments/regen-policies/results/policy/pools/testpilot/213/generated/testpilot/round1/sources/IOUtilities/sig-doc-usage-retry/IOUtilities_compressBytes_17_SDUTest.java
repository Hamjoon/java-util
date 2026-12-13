package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

/**
 * Fixed test for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 *
 * The original test asserted that the compressed byte array must be smaller than or equal to the
 * original data. For very small inputs (e.g., a short string) many compression algorithms actually
 * produce output that is slightly larger because of header information.  The contract of
 * {@code compressBytes} is only that it produces a *valid* compressed representation that can be
 * decompressed back to the original data – not that it always reduces size.
 *
 * This fixed version therefore:
 * <ul>
 *   <li>keeps the non‑empty check (compressed data must contain something)</li>
 *   <li>removes the size‑comparison assertion</li>
 *   <li>verifies that decompression yields exactly the original byte sequence</li>
 * </ul>
 */
public class IOUtilities_compressBytes_17_SDUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: original data
        byte[] originalBytes = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalBytes);

        // Act: compress into another FastByteArrayOutputStream
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Assert: compressed data should be non‑empty
        assertTrue("Compressed data should not be empty", compressedBytes.length > 0);

        // Uncompress and verify the content matches the original
        byte[] uncompressedBytes = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed data must match the original", originalBytes, uncompressedBytes);
    }
}
