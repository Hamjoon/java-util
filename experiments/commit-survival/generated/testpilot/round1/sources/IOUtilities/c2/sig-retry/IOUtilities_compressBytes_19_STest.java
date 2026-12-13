package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_19_STest {

    @Test
    public void testCompressBytes() throws Exception {
        // ----- Prepare a highly compressible payload -----
        String repeated = "The quick brown fox jumps over the lazy dog. ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            sb.append(repeated);
        }
        byte[] original = sb.toString().getBytes(StandardCharsets.UTF_8);

        // ----- Compress the whole array -----
        byte[] compressedWhole = IOUtilities.compressBytes(original, 0, original.length);

        // The compressed data should be smaller than the original for this repetitive input
        assertTrue("Compressed data should be smaller than original", compressedWhole.length < original.length);

        // ----- Decompress and verify integrity -----
        byte[] decompressedWhole = inflate(compressedWhole);
        assertArrayEquals("Decompressed whole data must equal original", original, decompressedWhole);

        // ----- Prepare a larger array with a prefix and suffix that are NOT to be compressed -----
        byte[] prefix = new byte[] { 1, 2, 3 };
        byte[] suffix = new byte[] { 4, 5, 6 };
        byte[] combined = new byte[prefix.length + original.length + suffix.length];
        System.arraycopy(prefix, 0, combined, 0, prefix.length);
        System.arraycopy(original, 0, combined, prefix.length, original.length);
        System.arraycopy(suffix, 0, combined, prefix.length + original.length, suffix.length);

        // ----- Compress only the middle (original) part using offset/len -----
        byte[] compressedMiddle = IOUtilities.compressBytes(combined, prefix.length, original.length);
        assertTrue("Compressed middle segment should be smaller than original segment",
                compressedMiddle.length < original.length);

        // ----- Decompress and verify that we get exactly the original segment back -----
        byte[] decompressedMiddle = inflate(compressedMiddle);
        assertArrayEquals("Decompressed middle segment must equal original segment", original, decompressedMiddle);
    }

    /**
     * Helper that inflates a byte array that was produced by IOUtilities.compressBytes.
     * The {@code IOUtilities.compressBytes} method uses a {@code Deflater} with {@code nowrap=true},
     * which produces raw DEFLATE data (no ZLIB header). Therefore we must create the {@code Inflater}
     * with {@code nowrap=true} as well.
     */
    private static byte[] inflate(byte[] data) throws DataFormatException {
        Inflater inflater = new Inflater(true); // raw DEFLATE (no ZLIB header)
        inflater.setInput(data);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count == 0) {
                // No progress – break to avoid infinite loop (should not happen for valid data)
                break;
            }
            baos.write(buffer, 0, count);
        }
        inflater.end();
        return baos.toByteArray();
    }
}
