package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Deflater;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class IOUtilities_uncompressBytes_21_STest {

    @Test
    public void testUncompressBytes() {
        // Original data to be compressed and later uncompressed
        String originalString = "Hello world! This is a test string for IOUtilities.uncompressBytes.";
        byte[] original = originalString.getBytes(StandardCharsets.UTF_8);

        // Compress the original data using java.util.zip.Deflater.
        // IOUtilities.uncompressBytes uses Inflater with 'nowrap' = true (raw deflate),
        // therefore we must create a Deflater with the same setting.
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(original);
        deflater.finish();

        byte[] compressedBuffer = new byte[original.length + 100]; // enough space
        int compressedLength = deflater.deflate(compressedBuffer);
        deflater.end();

        // Build a larger array that contains some leading and trailing garbage bytes
        Random rnd = new Random(0);
        int offset = 7; // non‑zero offset to test the offset parameter
        byte[] wrapper = new byte[offset + compressedLength + 5];
        // Fill leading bytes with random data
        for (int i = 0; i < offset; i++) {
            wrapper[i] = (byte) rnd.nextInt(256);
        }
        // Copy the compressed payload into the wrapper at the chosen offset
        System.arraycopy(compressedBuffer, 0, wrapper, offset, compressedLength);
        // Fill trailing bytes with random data
        for (int i = offset + compressedLength; i < wrapper.length; i++) {
            wrapper[i] = (byte) rnd.nextInt(256);
        }

        // Call the method under test
        byte[] result = IOUtilities.uncompressBytes(wrapper, offset, compressedLength);

        // Verify that the uncompressed result matches the original data
        assertArrayEquals(
                "The uncompressed bytes should be identical to the original input",
                original,
                result);
    }
}
