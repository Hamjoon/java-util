package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.zip.Inflater;
import java.util.zip.DataFormatException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_SBTest {

    @Test
    public void testCompressBytes() throws DataFormatException {
        // ----- Test with a non‑empty payload -----
        String originalString = "The quick brown fox jumps over the lazy dog. "
                + "Repeated text to ensure the data is compressible. "
                + "The quick brown fox jumps over the lazy dog.";
        byte[] original = originalString.getBytes(StandardCharsets.UTF_8);

        // compress
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed result should not be null", compressed);
        // compressed data should be smaller than the original for this repetitive input
        assertTrue("Compressed data should be smaller than original", compressed.length < original.length);

        // decompress using java.util.zip.Inflater
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        byte[] decompressed = new byte[original.length];
        int resultLength = inflater.inflate(decompressed);
        inflater.end();

        // verify length and content
        assertEquals("Decompressed length should match original length", original.length, resultLength);
        String roundTrip = new String(decompressed, 0, resultLength, StandardCharsets.UTF_8);
        assertEquals("Round‑trip string should equal original", originalString, roundTrip);

        // ----- Test with an empty array -----
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);
        // Decompress the empty payload
        Inflater emptyInflater = new Inflater();
        emptyInflater.setInput(compressedEmpty);
        byte[] decompressedEmpty = new byte[0];
        int emptyResultLength = emptyInflater.inflate(decompressedEmpty);
        emptyInflater.end();
        assertEquals("Decompressed empty length should be zero", 0, emptyResultLength);
    }
}
