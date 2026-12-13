package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;

public class IOUtilities_compressBytes_18_SBTest {

    @Test
    public void testCompressBytes() throws DataFormatException {
        // 1. Compress a highly compressible payload and verify size reduction.
        byte[] original = new byte[1000];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) 'a';
        }

        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressed.length < original.length);

        // 2. Decompress using java.util.zip.Inflater and verify we get the original back.
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        byte[] decompressed = new byte[original.length];
        int decompressedLength = inflater.inflate(decompressed);
        inflater.end();

        assertEquals("Decompressed length must match original length", original.length, decompressedLength);
        assertArrayEquals("Decompressed bytes must equal the original bytes", original, decompressed);

        // 3. Edge case: compress an empty array – should return an empty array (or at least length 0).
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);
        assertEquals("Compressed empty array should have length 0", 0, compressedEmpty.length);
    }
}
