package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Deflater;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[])}.
 */
public class IOUtilities_uncompressBytes_20_SBTest {

    @Test
    public void testUncompressBytes() {
        // ----- Test 1: normal data -----
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();
        // compress the original data using java.util.zip.Deflater
        Deflater deflater = new Deflater();
        deflater.setInput(original);
        deflater.finish();
        byte[] compressed = new byte[original.length + 100]; // enough space
        int compressedLength = deflater.deflate(compressed);
        deflater.end();

        // trim the compressed array to the actual length
        byte[] compressedExact = new byte[compressedLength];
        System.arraycopy(compressed, 0, compressedExact, 0, compressedLength);

        // now uncompress using the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedExact);
        assertArrayEquals("Uncompressed data should match the original", original, uncompressed);

        // ----- Test 2: empty array -----
        byte[] empty = new byte[0];
        // compress an empty array (Deflater returns 0 length)
        Deflater emptyDeflater = new Deflater();
        emptyDeflater.setInput(empty);
        emptyDeflater.finish();
        byte[] emptyCompressed = new byte[10];
        int emptyCompressedLength = emptyDeflater.deflate(emptyCompressed);
        emptyDeflater.end();

        byte[] emptyCompressedExact = new byte[emptyCompressedLength];
        System.arraycopy(emptyCompressed, 0, emptyCompressedExact, 0, emptyCompressedLength);

        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(emptyCompressedExact);
        assertArrayEquals("Uncompressing an empty compressed array should yield an empty array", empty, uncompressedEmpty);
    }
}
