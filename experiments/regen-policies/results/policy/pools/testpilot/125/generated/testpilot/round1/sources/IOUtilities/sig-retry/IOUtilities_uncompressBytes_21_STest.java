package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Deflater;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class IOUtilities_uncompressBytes_21_STest {

    @Test
    public void testUncompressBytes() throws Exception {
        // original data
        String original = "Hello, world! This is a test of IOUtilities.uncompressBytes.";
        byte[] originalBytes = original.getBytes(StandardCharsets.UTF_8);

        // compress using Deflater with nowrap=true (raw deflate, matches Inflater default in IOUtilities)
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(originalBytes);
        deflater.finish();

        byte[] tempCompressed = new byte[256];
        int compressedLen = deflater.deflate(tempCompressed);
        deflater.end();

        // keep only the actual compressed bytes
        byte[] compressed = Arrays.copyOf(tempCompressed, compressedLen);

        // invoke the method under test – IOUtilities.uncompressBytes expects only the compressed data
        byte[] result = IOUtilities.uncompressBytes(compressed);

        // verify the decompressed data matches the original
        assertArrayEquals("Decompressed bytes should equal the original bytes", originalBytes, result);

        // ensure a new array is returned (not the same reference as the source buffer)
        assertNotSame("Result should be a new array, not the original buffer", compressed, result);
    }
}
