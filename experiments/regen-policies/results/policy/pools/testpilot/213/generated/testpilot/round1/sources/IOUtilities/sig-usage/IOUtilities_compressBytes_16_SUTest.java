package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_16_SUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a source stream with repetitive data (good for compression)
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        String repetitive = "ABCDEF1234567890".repeat(100); // 1,600 bytes of predictable pattern
        original.write(repetitive.getBytes(StandardCharsets.UTF_8));

        // Act: compress the original stream into a new stream
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Assert: the compressed byte array is non‑empty and smaller than the original
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed output should not be null", compressedBytes);
        assertTrue("Compressed output should have length > 0", compressedBytes.length > 0);
        assertTrue("Compressed data should be smaller than original data",
                compressedBytes.length < original.size());

        // Verify that uncompressing yields the original data
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed data must match the original", original.toByteArray(), uncompressed);
    }
}
