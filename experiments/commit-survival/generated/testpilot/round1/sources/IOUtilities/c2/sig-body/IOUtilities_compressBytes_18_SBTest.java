package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;
import java.io.ByteArrayOutputStream;

public class IOUtilities_compressBytes_18_SBTest {

    @Test
    public void testCompressBytes() throws Exception {
        // 1. Test compressing a highly compressible byte array
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) 'A'; // repetitive data compresses well
        }

        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressed.length < original.length);

        // Decompress using java.util.zip.Inflater to verify round‑trip integrity
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count == 0 && inflater.needsInput()) {
                break; // safety break to avoid infinite loop on malformed data
            }
            baos.write(buffer, 0, count);
        }
        byte[] decompressed = baos.toByteArray();
        assertArrayEquals("Decompressed data must match the original", original, decompressed);

        // 2. Test compressing an empty array – should return an empty (or zero‑length) array
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);
        assertEquals("Compressed empty array should have length 0", 0, compressedEmpty.length);
    }
}
