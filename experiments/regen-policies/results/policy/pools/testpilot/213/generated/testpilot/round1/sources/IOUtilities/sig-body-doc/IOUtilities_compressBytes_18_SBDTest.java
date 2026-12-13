package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

public class IOUtilities_compressBytes_18_SBDTest {

    @Test
    public void testCompressBytes() throws Exception {
        // Arrange: create a reasonably sized input that compresses well
        String text = "The quick brown fox jumps over the lazy dog. ".repeat(20);
        byte[] original = text.getBytes(StandardCharsets.UTF_8);

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: basic sanity checks
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed result should have a length greater than zero", compressed.length > 0);
        assertTrue("Compressed data should be smaller than the original for compressible input",
                compressed.length < original.length);

        // Decompress to verify the content matches the original
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        GZIPInputStream gis = new GZIPInputStream(bais);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int read;
        while ((read = gis.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }
        byte[] decompressed = baos.toByteArray();

        assertArrayEquals("Decompressed bytes must equal the original input", original, decompressed);
    }
}
