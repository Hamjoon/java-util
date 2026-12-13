package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_16_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a source stream with highly compressible data
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        for (int i = 0; i < 1024; i++) {
            original.write("aaaaaaaaaa".getBytes()); // 10 'a's per iteration → 10 KB total
        }
        byte[] originalBytes = original.toByteArray();

        // Act: compress the data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Assert: compressed output should be smaller than the original
        assertTrue("Compressed data should be smaller than original",
                compressedBytes.length < originalBytes.length);

        // Assert: decompress and verify round‑trip integrity
        try (GZIPInputStream gzipIn = new GZIPInputStream(new ByteArrayInputStream(compressedBytes));
             ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[512];
            int read;
            while ((read = gzipIn.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }

            assertArrayEquals("Decompressed bytes must match the original bytes",
                    originalBytes, decompressed.toByteArray());
        }
    }
}
