package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

public class IOUtilities_compressBytes_16_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a repetitive string so that compression will be effective
        String originalString = "The quick brown fox jumps over the lazy dog. ".repeat(100);
        byte[] originalBytes = originalString.getBytes(StandardCharsets.UTF_8);

        // Original ByteArrayOutputStream containing the data to compress
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Destination ByteArrayOutputStream that will receive the compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Call the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written to the compressed stream
        assertTrue("Compressed output should not be empty", compressed.size() > 0);
        // Verify that compression actually reduced the size for repetitive data
        assertTrue("Compressed output should be smaller than original", compressed.size() < original.size());

        // Decompress the data to ensure it matches the original content
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
        try (GZIPInputStream gis = new GZIPInputStream(bais);
             ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }

            String decompressedString = decompressed.toString(StandardCharsets.UTF_8.name());
            assertEquals("Decompressed data should equal the original string", originalString, decompressedString);
        }

        // Ensure the original stream's content has not been altered by the compression method
        String originalAfter = original.toString(StandardCharsets.UTF_8.name());
        assertEquals("Original stream should remain unchanged after compression", originalString, originalAfter);
    }
}
