package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.Inflater;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_STest {

    @Test
    public void testCompressBytes() throws Exception {
        // Arrange – create a highly compressible payload
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        byte[] payload = new byte[4096];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = 'A';               // repetitive data compresses well
        }
        original.write(payload);

        // Act – compress the payload
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Assert – the compressed data should be smaller than the original
        assertTrue("Compressed data should be smaller than original",
                compressed.size() < original.size());

        // Decompress the data using java.util.zip.Inflater to verify loss‑less compression.
        // IOUtilities.compressBytes writes raw DEFLATE data (no ZLIB header), so we must use
        // an Inflater with 'nowrap' set to true.
        byte[] compressedBytes = compressed.toByteArray();
        Inflater inflater = new Inflater(true); // true => no ZLIB header
        inflater.setInput(compressedBytes);

        ByteArrayOutputStream decompressedOut = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count == 0) {
                if (inflater.needsInput()) {
                    break; // No more input – should not happen for well‑formed data
                }
                // If no progress but not finished, avoid infinite loop
                break;
            }
            decompressedOut.write(buffer, 0, count);
        }
        inflater.end();

        byte[] decompressed = decompressedOut.toByteArray();

        // The decompressed bytes must be identical to the original payload
        assertArrayEquals("Decompressed bytes must match the original payload",
                original.toByteArray(), decompressed);
    }
}
