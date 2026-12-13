package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;

public class IOUtilities_compressBytes_19_STest {

    @Test
    public void testCompressBytes() throws DataFormatException {
        // Prepare a source array with a recognizable pattern
        byte[] source = new byte[100];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i % 256);
        }

        // Define a sub‑range to compress (offset + length)
        int offset = 10;
        int length = 50;
        byte[] expected = Arrays.copyOfRange(source, offset, offset + length);

        // Exercise the method under test
        byte[] compressed = IOUtilities.compressBytes(source, offset, length);

        // Verify that compression produced a non‑null, smaller result
        assertNotNull("Compressed array should not be null", compressed);
        assertTrue("Compressed data should be smaller than the original slice",
                compressed.length < length);

        // Decompress using java.util.zip.Inflater (IOUtilities does not expose a decompress method)
        byte[] decompressed = inflate(compressed, length);

        // Verify the decompressed data matches the original slice
        assertArrayEquals("Decompressed data must equal the original slice", expected, decompressed);
    }

    /**
     * Helper that inflates the given compressed byte array assuming the original
     * (uncompressed) length is known.
     *
     * @param compressed the compressed data produced by IOUtilities.compressBytes
     * @param expectedLength the expected length of the uncompressed data
     * @return the uncompressed byte array
     * @throws DataFormatException if the compressed data format is invalid
     */
    private static byte[] inflate(byte[] compressed, int expectedLength) throws DataFormatException {
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        byte[] result = new byte[expectedLength];
        int actualLength = inflater.inflate(result);
        inflater.end();

        // The inflater should have produced exactly the expected number of bytes.
        // If it produced fewer, truncate; if more, copy only the needed part.
        if (actualLength != expectedLength) {
            result = Arrays.copyOf(result, actualLength);
        }
        return result;
    }
}
