package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_16_SBUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create some sample data
        String originalText = "The quick brown fox jumps over the lazy dog 1234567890 !@#$%^&*()";
        byte[] originalBytes = originalText.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Act: compress the data into a second ByteArrayOutputStream
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Assert: the compressed stream is not empty
        assertTrue("Compressed output should contain data", compressed.size() > 0);

        // Uncompress the data and verify it matches the original
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals("Uncompressed data must equal the original", originalBytes, uncompressed);
    }
}
