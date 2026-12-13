package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;

public class IOUtilities_compressBytes_18_STest {

    @Test
    public void testCompressBytes() throws Exception {
        // Create a highly compressible byte array (repeating pattern)
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i % 4); // pattern 0,1,2,3,0,1,2,3,...
        }

        // Compress the byte array using the method under test
        byte[] compressed = IOUtilities.compressBytes(original);

        // Basic sanity checks
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for a compressible input",
                compressed.length < original.length);

        // Decompress the data back to verify integrity
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        byte[] decompressed = new byte[original.length];
        int decompressedLength = inflater.inflate(decompressed);
        inflater.end();

        // Verify that the decompressed length matches the original length
        assertEquals("Decompressed length should equal original length",
                original.length, decompressedLength);

        // Verify that the content matches exactly
        assertArrayEquals("Decompressed bytes should match the original bytes", original, decompressed);
    }
}
