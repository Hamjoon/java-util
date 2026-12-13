package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

public class IOUtilities_compressBytes_16_SBDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – repetitive content to make compression effective
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("The quick brown fox jumps over the lazy dog. ");
        }
        byte[] originalBytes = sb.toString().getBytes(StandardCharsets.UTF_8);

        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Destination stream for compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Call the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written and that compression reduced size
        assertTrue("Compressed output should not be empty", compressed.size() > 0);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressed.size() < original.size());

        // Decompress the data to verify integrity
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressed = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gzipIn.close();

        // Assert that the decompressed bytes match the original bytes
        assertArrayEquals("Decompressed data must equal the original data",
                originalBytes, decompressed.toByteArray());
    }
}
