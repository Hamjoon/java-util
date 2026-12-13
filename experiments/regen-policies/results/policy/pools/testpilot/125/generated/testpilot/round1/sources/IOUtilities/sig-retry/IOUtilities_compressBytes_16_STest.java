package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;

public class IOUtilities_compressBytes_16_STest {

    @Test
    public void testCompressBytes() throws IOException, DataFormatException {
        // Prepare original data – repetitive content to ensure compression works
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        for (int i = 0; i < 10_000; i++) {
            original.write("The quick brown fox jumps over the lazy dog. ".getBytes());
        }

        // Destination stream for compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Call the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that compression actually reduced the size
        assertTrue("Compressed data should be smaller than original",
                compressed.size() < original.size());

        // Decompress the data to verify integrity.
        // IOUtilities.compressBytes writes raw deflate data (no ZLIB header),
        // therefore we must create the Inflater with 'nowrap' set to true.
        Inflater inflater = new Inflater(true);
        inflater.setInput(compressed.toByteArray());

        ByteArrayOutputStream decompressed = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count == 0 && inflater.needsInput()) {
                break; // safety break – should not happen for well‑formed data
            }
            decompressed.write(buffer, 0, count);
        }
        inflater.end();

        // The decompressed bytes must match the original bytes exactly
        assertArrayEquals("Decompressed data must equal the original data",
                original.toByteArray(),
                decompressed.toByteArray());
    }
}
