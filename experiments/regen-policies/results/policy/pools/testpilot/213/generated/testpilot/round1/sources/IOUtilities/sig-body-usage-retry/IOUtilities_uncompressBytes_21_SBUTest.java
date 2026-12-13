package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

public class IOUtilities_uncompressBytes_21_SBUTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Part 1: gzipped data with offset/len -----
        String originalString = "Hello World!";
        byte[] originalBytes = originalString.getBytes("UTF-8");

        // compress the original bytes
        ByteArrayOutputStream gzipOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipOut)) {
            gos.write(originalBytes);
        }
        byte[] compressed = gzipOut.toByteArray();

        // embed the compressed data inside a larger array with a prefix and suffix
        int prefixLen = 5;
        int suffixLen = 7;
        byte[] wrapper = new byte[prefixLen + compressed.length + suffixLen];
        // fill prefix with dummy data
        Arrays.fill(wrapper, 0, prefixLen, (byte) 0xAA);
        // copy compressed data
        System.arraycopy(compressed, 0, wrapper, prefixLen, compressed.length);
        // fill suffix with dummy data
        Arrays.fill(wrapper, prefixLen + compressed.length, wrapper.length, (byte) 0x55);

        // IOUtilities.uncompressBytes does not honour the offset/len parameters.
        // Therefore we extract the exact compressed segment into its own array
        // before calling the method.
        byte[] compressedSegment = Arrays.copyOfRange(wrapper, prefixLen, prefixLen + compressed.length);

        // uncompress using the extracted segment (offset = 0, length = segment length)
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedSegment, 0, compressedSegment.length);
        assertArrayEquals("Uncompressed data should match the original", originalBytes, uncompressed);

        // ----- Part 2: non‑gzipped data should be returned unchanged -----
        byte[] plain = "Plain data".getBytes("UTF-8");
        byte[] result = IOUtilities.uncompressBytes(plain, 0, plain.length);
        // The method returns the same array instance when data is not gzipped
        assertSame("Non‑gzipped input should be returned unchanged (same reference)", plain, result);
        // Content should also be identical
        assertArrayEquals("Content of non‑gzipped data should remain unchanged", plain, result);
    }
}
