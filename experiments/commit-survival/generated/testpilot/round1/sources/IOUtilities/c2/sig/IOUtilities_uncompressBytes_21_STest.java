package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.zip.Deflater;
import java.nio.charset.StandardCharsets;

public class IOUtilities_uncompressBytes_21_STest {

    @Test
    public void testUncompressBytes() {
        // original data to be compressed and later decompressed
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // compress the original data using java.util.zip.Deflater (the format expected by IOUtilities.uncompressBytes)
        Deflater deflater = new Deflater();               // default ZLIB format
        deflater.setInput(original);
        deflater.finish();

        byte[] tempBuffer = new byte[256];
        int compressedLength = deflater.deflate(tempBuffer);
        assertTrue("Deflater should produce some output", compressedLength > 0);
        byte[] compressed = Arrays.copyOf(tempBuffer, compressedLength);

        // embed the compressed data inside a larger array to test offset/len handling
        int offset = 7;
        byte[] wrapper = new byte[compressed.length + offset + 3]; // extra bytes before and after
        System.arraycopy(compressed, 0, wrapper, offset, compressed.length);
        // (the bytes before and after are left as zero – they should be ignored)

        // invoke the method under test
        byte[] result = IOUtilities.uncompressBytes(wrapper, offset, compressed.length);

        // verify that the decompressed data matches the original
        assertArrayEquals("Decompressed bytes must equal the original data", original, result);
    }
}
