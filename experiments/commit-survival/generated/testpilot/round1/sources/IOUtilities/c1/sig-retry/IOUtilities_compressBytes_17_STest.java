package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_STest {

    @Test
    public void testCompressBytes() throws IOException {
        // ------------------------------------------------------------
        // Arrange – create a highly compressible byte array
        // ------------------------------------------------------------
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        // 10 KB of repeating pattern "ABCD"
        for (int i = 0; i < 10 * 1024; i++) {
            original.write('A' + (i % 4)); // cycles through A,B,C,D
        }
        byte[] originalBytes = original.toByteArray();
        assertEquals(10 * 1024, originalBytes.length); // sanity check

        // ------------------------------------------------------------
        // Act – compress the data
        // ------------------------------------------------------------
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // ------------------------------------------------------------
        // Assert – compressed data is smaller and can be decompressed back
        // ------------------------------------------------------------
        // 1. The compressed representation must be smaller for a highly
        //    compressible input.
        assertTrue("Compressed data should be smaller than original",
                compressedBytes.length < originalBytes.length);

        // 2. Decompress the data and verify it matches the original.
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
             GZIPInputStream gzipIn = new GZIPInputStream(bais);
             FastByteArrayOutputStream decompressed = new FastByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int read;
            while ((read = gzipIn.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }

            byte[] decompressedBytes = decompressed.toByteArray();
            assertArrayEquals("Decompressed bytes must equal the original bytes",
                    originalBytes, decompressedBytes);
        }
    }
}
