package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.zip.Inflater;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_19_STest {

    /**
     * The {@link IOUtilities#compressBytes(byte[], int, int)} method uses a {@code Deflater}
     * with {@code nowrap = true}, i.e. it produces a *raw* DEFLATE stream (no ZLIB header).
     * Therefore the corresponding {@link Inflater} must also be created with {@code nowrap = true}
     * to avoid the “incorrect header check” {@code DataFormatException} that the original test
     * experienced.
     */
    @Test
    public void testCompressBytes() throws Exception {
        // Prepare a source array that is highly compressible
        String text = "The quick brown fox jumps over the lazy dog. ".repeat(20);
        byte[] source = text.getBytes(StandardCharsets.UTF_8);

        // -------------------------------------------------
        // 1. Compress the whole array and verify size
        // -------------------------------------------------
        byte[] compressed = IOUtilities.compressBytes(source, 0, source.length);
        assertNotNull("Compressed result must not be null", compressed);
        assertTrue("Compressed data should be smaller than original", compressed.length < source.length);
        assertTrue("Compressed data should not be empty", compressed.length > 0);

        // -------------------------------------------------
        // 2. Decompress using a raw Inflater (nowrap = true)
        // -------------------------------------------------
        Inflater inflater = new Inflater(true);               // raw DEFLATE, no ZLIB header
        inflater.setInput(compressed);
        byte[] decompressed = new byte[source.length];
        int totalRead = 0;
        while (!inflater.finished() && totalRead < decompressed.length) {
            int read = inflater.inflate(decompressed, totalRead, decompressed.length - totalRead);
            totalRead += read;
            if (read == 0 && inflater.needsInput()) {
                break; // should not happen, but protects against infinite loop
            }
        }
        inflater.end();

        assertEquals("Decompressed length should match original length", source.length, totalRead);
        assertArrayEquals("Decompressed bytes should equal original bytes", source, decompressed);

        // -------------------------------------------------
        // 3. Test offset/len handling: embed the source in a larger buffer
        // -------------------------------------------------
        byte[] wrapper = new byte[source.length + 10];
        System.arraycopy(source, 0, wrapper, 5, source.length); // offset 5, length source.length
        byte[] compressedSlice = IOUtilities.compressBytes(wrapper, 5, source.length);
        assertNotNull("Compressed slice must not be null", compressedSlice);
        assertTrue("Compressed slice should not be empty", compressedSlice.length > 0);

        // -------------------------------------------------
        // 4. Decompress the slice and compare to the original source
        // -------------------------------------------------
        Inflater inflater2 = new Inflater(true);               // raw DEFLATE
        inflater2.setInput(compressedSlice);
        byte[] decompressedSlice = new byte[source.length];
        int sliceRead = 0;
        while (!inflater2.finished() && sliceRead < decompressedSlice.length) {
            int read = inflater2.inflate(decompressedSlice, sliceRead,
                                         decompressedSlice.length - sliceRead);
            sliceRead += read;
            if (read == 0 && inflater2.needsInput()) {
                break;
            }
        }
        inflater2.end();

        assertEquals("Slice decompressed length should match original length", source.length, sliceRead);
        assertArrayEquals("Slice decompressed bytes should equal original bytes", source, decompressedSlice);
    }
}
