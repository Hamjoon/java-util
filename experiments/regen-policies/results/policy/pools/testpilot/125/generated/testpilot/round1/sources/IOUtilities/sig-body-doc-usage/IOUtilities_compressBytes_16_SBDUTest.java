package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_16_SBDUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare repetitive data so that compression yields a smaller result
        String originalText = "This is some test data. This is some test data. This is some test data.";
        byte[] originalBytes = originalText.getBytes(StandardCharsets.UTF_8);

        // Write the data into a ByteArrayOutputStream (the "original" stream)
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Stream that will receive the compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Invoke the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written and that it is smaller than the input
        byte[] compressedBytes = compressed.toByteArray();
        assertTrue("Compressed data should be smaller than original for repetitive content",
                compressedBytes.length < original.size());

        // Decompress using the complementary utility method and verify round‑trip integrity
        byte[] uncompressedBytes = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Decompressed bytes must match the original input", originalBytes, uncompressedBytes);
    }
}
