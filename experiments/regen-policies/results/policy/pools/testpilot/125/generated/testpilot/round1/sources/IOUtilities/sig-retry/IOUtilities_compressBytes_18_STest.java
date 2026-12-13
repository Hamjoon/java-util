package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_18_STest {

    @Test
    public void testCompressBytes() throws Exception {
        // Arrange: create a reasonably compressible byte array
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i % 16); // repeating pattern makes compression effective
        }

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compressed data is not null and smaller than the original
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original", compressed.length < original.length);

        // Decompress the data using GZIPInputStream (the format used by IOUtilities.compressBytes)
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        byte[] buffer = new byte[256];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }

        gzipIn.close();
        byte[] decompressed = baos.toByteArray();

        // Verify that the decompressed bytes match the original input
        assertArrayEquals("Decompressed bytes should equal the original", original, decompressed);
    }
}
