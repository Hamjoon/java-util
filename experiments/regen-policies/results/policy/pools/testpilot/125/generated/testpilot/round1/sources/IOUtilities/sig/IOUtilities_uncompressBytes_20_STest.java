package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Deflater;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_uncompressBytes_20_STest {

    @Test
    public void testUncompressBytes() throws Exception {
        // Prepare original data
        byte[] original = "Hello, world! This is a test of uncompressBytes.".getBytes(StandardCharsets.UTF_8);

        // Compress the data using java.util.zip.Deflater (the same algorithm IOUtilities uses)
        Deflater deflater = new Deflater();
        deflater.setInput(original);
        deflater.finish();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            baos.write(buffer, 0, count);
        }
        byte[] compressed = baos.toByteArray();

        // Now uncompress using the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Verify that the uncompressed bytes match the original
        assertArrayEquals("Uncompressed data should equal the original", original, uncompressed);

        // Additional sanity check: an empty input should return an empty array (no exception)
        byte[] emptyInput = new byte[0];
        byte[] emptyResult = IOUtilities.uncompressBytes(emptyInput);
        assertArrayEquals("Empty input should yield empty output", emptyInput, emptyResult);
    }
}
