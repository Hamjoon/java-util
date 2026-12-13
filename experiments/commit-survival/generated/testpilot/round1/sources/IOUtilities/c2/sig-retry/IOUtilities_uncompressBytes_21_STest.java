package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.zip.Deflater;
import java.nio.charset.StandardCharsets;

/**
 * Fixed test for {@link IOUtilities#uncompressBytes(byte[], int, int)}.
 *
 * The original test used the default {@link Deflater} constructor which produces
 * ZLIB‑wrapped data (a two‑byte header and a checksum).  The {@code uncompressBytes}
 * implementation expects *raw* DEFLATE data (no wrapper).  By creating the
 * {@code Deflater} with {@code nowrap = true} we generate the correct format,
 * allowing the method under test to correctly inflate the data.
 */
public class IOUtilities_uncompressBytes_21_STest {

    @Test
    public void testUncompressBytes() {
        // original data to be compressed and later decompressed
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // compress the original data using raw DEFLATE format (no ZLIB header)
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true); // nowrap = true
        deflater.setInput(original);
        deflater.finish();

        byte[] tempBuffer = new byte[256];
        int compressedLength = deflater.deflate(tempBuffer);
        assertTrue("Deflater should produce some output", compressedLength > 0);
        byte[] compressed = Arrays.copyOf(tempBuffer, compressedLength);

        // embed the compressed data inside a larger array to test offset/len handling
        int offset = 7;
        byte[] wrapper = new byte[compressed.length + offset + 3]; // extra bytes before and after
        System.arraycopy(compressed, 0, wrapper, offset, compressed.length);
        // (the bytes before and after are left as zero – they should be ignored)

        // invoke the method under test
        byte[] result = IOUtilities.uncompressBytes(wrapper, offset, compressed.length);

        // verify that the decompressed data matches the original
        assertArrayEquals("Decompressed bytes must equal the original data", original, result);
    }
}
