package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

public class IOUtilities_uncompressBytes_20_STest {

    @Test
    public void testUncompressBytes() throws IOException {
        // Arrange: create a known byte array and compress it with GZIP
        String originalString = "Hello, world! This is a test of IOUtilities.uncompressBytes.";
        byte[] originalBytes = originalString.getBytes("UTF-8");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(baos)) {
            gzipOut.write(originalBytes);
        }
        byte[] compressedBytes = baos.toByteArray();

        // Act: uncompress using the method under test
        byte[] resultBytes = IOUtilities.uncompressBytes(compressedBytes);

        // Assert: the result matches the original byte array
        assertArrayEquals("The uncompressed bytes should equal the original bytes", originalBytes, resultBytes);

        // Additional sanity checks
        assertNotNull("Result should not be null", resultBytes);
        assertEquals("Result length should match original length", originalBytes.length, resultBytes.length);
    }
}
