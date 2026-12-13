package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Inflater;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_19_STest {

    @Test
    public void testCompressBytes() throws Exception {
        // Prepare a source array that is highly compressible
        String text = "The quick brown fox jumps over the lazy dog. ".repeat(20);
        byte[] source = text.getBytes(StandardCharsets.UTF_8);

        // Compress the whole array
        byte[] compressed = IOUtilities.compressBytes(source, 0, source.length);
        // The compressed data should be smaller than the original for this repetitive input
        assertTrue("Compressed data should be smaller than original", compressed.length < source.length);
        assertNotNull(compressed);
        assertTrue(compressed.length > 0);

        // Decompress using Inflater (raw deflate, no ZLIB header)
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        byte[] decompressed = new byte[source.length];
        int resultLen = inflater.inflate(decompressed);
        inflater.end();

        // Verify that the decompressed length matches the original length
        assertEquals("Decompressed length should match original length", source.length, resultLen);
        // Verify that the content matches exactly
        assertArrayEquals("Decompressed bytes should equal original bytes", source, decompressed);

        // Now test offset/len handling: embed the source in a larger buffer
        byte[] wrapper = new byte[source.length + 10];
        System.arraycopy(source, 0, wrapper, 5, source.length); // offset 5, length source.length
        byte[] compressedSlice = IOUtilities.compressBytes(wrapper, 5, source.length);
        assertNotNull(compressedSlice);
        assertTrue(compressedSlice.length > 0);

        // Decompress the slice and compare to the original source
        Inflater inflater2 = new Inflater();
        inflater2.setInput(compressedSlice);
        byte[] decompressedSlice = new byte[source.length];
        int sliceLen = inflater2.inflate(decompressedSlice);
        inflater2.end();

        assertEquals("Slice decompressed length should match original length", source.length, sliceLen);
        assertArrayEquals("Slice decompressed bytes should equal original bytes", source, decompressedSlice);
    }
}
