package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Deflater;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class IOUtilities_uncompressBytes_20_SBTest {

    @Test
    public void testUncompressBytes() throws IOException {
        // Original data to be compressed and then uncompressed
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Compress the original data using java.util.zip.Deflater
        Deflater deflater = new Deflater();
        deflater.setInput(original);
        deflater.finish();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            baos.write(buffer, 0, count);
        }
        deflater.end();
        byte[] compressed = baos.toByteArray();

        // Ensure that compression actually reduced the size (sanity check)
        assertTrue("Compressed data should be smaller than original", compressed.length < original.length);

        // Use the method under test to uncompress the data
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Verify that the uncompressed data matches the original
        assertArrayEquals("Uncompressed bytes must equal the original bytes", original, uncompressed);
    }
}
