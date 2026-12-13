package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

public class IOUtilities_compressBytes_16_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data
        String text = "The quick brown fox jumps over the lazy dog. ";
        // repeat to make the data sizable for compression
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append(text);
        }
        byte[] originalBytes = sb.toString().getBytes("UTF-8");

        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Destination for compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Exercise the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that compression actually reduced the size
        assertTrue("Compressed data should be smaller than original",
                compressed.size() < original.size());

        // Decompress the data to verify integrity
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressed = new ByteArrayOutputStream();

        byte[] buffer = new byte[8192];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gzipIn.close();

        // Verify that the decompressed bytes match the original bytes
        assertArrayEquals("Decompressed data must match the original",
                originalBytes, decompressed.toByteArray());
    }
}
