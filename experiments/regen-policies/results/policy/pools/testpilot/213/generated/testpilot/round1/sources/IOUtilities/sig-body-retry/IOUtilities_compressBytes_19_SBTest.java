package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[], int, int)}.
 */
public class IOUtilities_compressBytes_19_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a reasonably compressible byte array.
        byte[] data = ("The quick brown fox jumps over the lazy dog. " +
                       "The quick brown fox jumps over the lazy dog. " +
                       "The quick brown fox jumps over the lazy dog.").getBytes(StandardCharsets.UTF_8);

        // Use a non‑zero offset and length that does not cover the whole array.
        int offset = 10;
        int len = data.length - 20; // exclude first 10 and last 10 bytes

        // Compress the selected slice.
        byte[] compressed = IOUtilities.compressBytes(data, offset, len);
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than the original slice",
                compressed.length < len);

        // Decompress and verify we get back the original slice.
        // IOUtilities.compressBytes uses Deflater with nowrap=true (raw deflate),
        // therefore we must use an Inflater with nowrap=true as well.
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        Inflater inflater = new Inflater(true); // raw deflate, no ZLIB header
        InflaterInputStream iis = new InflaterInputStream(bais, inflater);
        byte[] decompressed = new byte[len];
        int totalRead = 0;
        int read;
        while (totalRead < len && (read = iis.read(decompressed, totalRead, len - totalRead)) != -1) {
            totalRead += read;
        }
        iis.close(); // also closes the underlying Inflater

        assertEquals("Decompressed length should match original slice length", len, totalRead);
        byte[] expected = Arrays.copyOfRange(data, offset, offset + len);
        assertArrayEquals("Decompressed bytes should equal the original slice",
                expected, Arrays.copyOf(decompressed, totalRead));

        // Verify that a null input array results in a RuntimeException with the expected message.
        try {
            IOUtilities.compressBytes(null, 0, 0);
            fail("Expected RuntimeException when input byte array is null");
        } catch (RuntimeException e) {
            assertThat("Exception message should mention null byte array",
                    e.getMessage(), Matchers.containsString("Byte array cannot be null"));
        }
    }
}
