package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.util.zip.Deflater;

import static org.junit.Assert.assertArrayEquals;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[])}.
 */
public class IOUtilities_uncompressBytes_20_SBTest {

    @Test
    public void testUncompressBytes() {
        // ----- 1. Normal data -------------------------------------------------
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();

        // Compress the original data using the same raw DEFLATE format that IOUtilities expects.
        // The second argument 'true' tells Deflater to use the "nowrap" mode (no ZLIB header/footer).
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(original);
        deflater.finish();

        byte[] buffer = new byte[256];
        int compressedLength = deflater.deflate(buffer);
        deflater.end();

        byte[] compressed = new byte[compressedLength];
        System.arraycopy(buffer, 0, compressed, 0, compressedLength);

        // Now uncompress using the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data should match the original", original, uncompressed);

        // ----- 2. Empty input -------------------------------------------------
        byte[] emptyCompressed = new byte[0];
        byte[] emptyUncompressed = IOUtilities.uncompressBytes(emptyCompressed);
        assertArrayEquals("Uncompressing an empty array should return an empty array",
                new byte[0], emptyUncompressed);
    }
}
