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

        byte[] compressed = new byte[256];
        int compressedLen = deflater.deflate(compressed);
        deflater.end();

        // create a buffer with a prefix and suffix to test offset/len handling
        byte[] prefix = new byte[] { 0x01, 0x02, 0x03, 0x04 };
        byte[] suffix = new byte[] { 0x0A, 0x0B };
        byte[] buffer = new byte[prefix.length + compressedLen + suffix.length];
        System.arraycopy(prefix, 0, buffer, 0, prefix.length);
        System.arraycopy(compressed, 0, buffer, prefix.length, compressedLen);
        System.arraycopy(suffix, 0, buffer, prefix.length + compressedLen, suffix.length);

        // invoke the method under test
        byte[] result = IOUtilities.uncompressBytes(buffer, prefix.length, compressedLen);

        // verify the decompressed data matches the original
        assertArrayEquals("Decompressed bytes should equal the original bytes", originalBytes, result);

        // ensure a new array is returned (not the same reference as the source buffer)
        assertNotSame("Result should be a new array, not the original buffer", buffer, result);
    }
}
