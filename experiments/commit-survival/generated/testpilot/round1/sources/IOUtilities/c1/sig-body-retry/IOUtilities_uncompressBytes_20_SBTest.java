package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[])}.
 */
public class IOUtilities_uncompressBytes_20_SBTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Test 1: normal data -----
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();

        // compress the original data using GZIP (the format expected by IOUtilities.uncompressBytes)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(original);
        }
        byte[] compressed = baos.toByteArray();

        // now uncompress using the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data should match the original", original, uncompressed);

        // ----- Test 2: empty array -----
        byte[] empty = new byte[0];

        // compress an empty array using GZIP
        ByteArrayOutputStream emptyBaos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(emptyBaos)) {
            gzip.write(empty);
        }
        byte[] emptyCompressed = emptyBaos.toByteArray();

        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(emptyCompressed);
        assertArrayEquals("Uncompressing an empty compressed array should yield an empty array", empty, uncompressedEmpty);
    }
}
