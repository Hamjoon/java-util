package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class IOUtilities_compressBytes_19_SUTest {

    @Test
    public void testCompressBytes() {
        // Prepare a deterministic byte array
        byte[] data = new byte[256];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }

        // Define the slice we want to compress
        int offset = 50;
        int len = 100;
        byte[] expectedSlice = Arrays.copyOfRange(data, offset, offset + len);

        // Compress only the slice
        byte[] compressedSlice = IOUtilities.compressBytes(data, offset, len);
        assertNotNull("Compressed slice must not be null", compressedSlice);

        // Decompress and verify it matches the original slice
        byte[] decompressedSlice = IOUtilities.uncompressBytes(compressedSlice);
        assertArrayEquals("Decompressed slice should equal the original slice",
                expectedSlice, decompressedSlice);

        // Additional sanity check: compress the whole array and compare the same slice after decompression
        byte[] compressedWhole = IOUtilities.compressBytes(data);
        byte[] decompressedWhole = IOUtilities.uncompressBytes(compressedWhole);
        byte[] sliceFromWhole = Arrays.copyOfRange(decompressedWhole, offset, offset + len);
        assertArrayEquals("Slice taken from whole decompressed array should equal the original slice",
                expectedSlice, sliceFromWhole);
    }
}
