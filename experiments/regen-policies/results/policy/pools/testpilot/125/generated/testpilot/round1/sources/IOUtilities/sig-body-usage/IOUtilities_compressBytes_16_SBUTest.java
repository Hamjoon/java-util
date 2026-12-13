package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_16_SBUTest {

    @Test
    public void testCompressBytes() throws Exception {
        // Prepare original data – a repetitive string that compresses well
        String data = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(data.getBytes(StandardCharsets.UTF_8));

        // Compress the data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Verify that something was written
        assertNotNull(compressedBytes);
        assertTrue("Compressed output should not be empty", compressedBytes.length > 0);

        // Decompress and verify round‑trip integrity
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Decompressed bytes must match the original", original.toByteArray(), uncompressed);

        // For highly repetitive data the compressed size should be smaller than the original
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressedBytes.length < original.toByteArray().length);
    }
}
