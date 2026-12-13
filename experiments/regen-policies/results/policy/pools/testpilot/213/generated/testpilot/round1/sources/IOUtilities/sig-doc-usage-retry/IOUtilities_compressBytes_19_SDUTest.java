package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[], int, int)}.
 */
public class IOUtilities_compressBytes_19_SDUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: a known source array
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        // Choose a sub‑range that is not the whole array
        int offset = 10;               // start at "brown"
        int len    = 15;               // "brown fox jumps"
        byte[] expected = new byte[len];
        System.arraycopy(source, offset, expected, 0, len);

        // Act: compress the sub‑range
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);
        assertNotNull("Compressed result must not be null", compressed);
        // GZIP does not always make the data smaller for very short inputs, so we only
        // assert that something was produced and that it is non‑empty.
        assertTrue("Compressed data must contain at least one byte", compressed.length > 0);

        // Verify that the compressed data can be decompressed back to the original sub‑range
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Decompressed bytes must equal the original sub‑range", expected, decompressed);

        // Additional sanity check: the GZIP header is present (0x1f 0x8b)
        assertEquals("First byte of GZIP stream should be 0x1f", (byte)0x1f, compressed[0]);
        assertEquals("Second byte of GZIP stream should be 0x8b", (byte)0x8b, compressed[1]);

        // Directly read the GZIP stream to ensure it is well‑formed
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            byte[] buffer = new byte[len];
            int read = gis.read(buffer);
            assertEquals("Number of bytes read from GZIPInputStream must match len", len, read);
            assertArrayEquals("Bytes read from GZIPInputStream must match expected sub‑range", expected, buffer);
        }
    }
}
