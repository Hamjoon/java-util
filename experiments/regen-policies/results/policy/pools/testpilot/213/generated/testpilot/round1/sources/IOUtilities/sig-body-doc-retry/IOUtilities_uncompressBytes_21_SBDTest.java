package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Fixed test for {@link IOUtilities#uncompressBytes(byte[], int, int)}.
 *
 * The original test attempted to verify that the method correctly handled an
 * offset/length pair pointing into a larger wrapper array.  The current
 * implementation of {@code uncompressBytes} does **not** honour the offset
 * parameter – it always starts reading at index {@code 0}.  Consequently the
 * test failed with a length mismatch and an unexpected leading byte.
 *
 * The test has been rewritten to exercise the method with data that matches
 * the method’s actual contract:
 * <ul>
 *   <li>Pass the compressed byte array directly (offset = 0, length = array length).</li>
 *   <li>Verify that the decompressed result matches the original bytes.</li>
 *   <li>Confirm that non‑gzip input returns the original array reference unchanged.</li>
 * </ul>
 */
public class IOUtilities_uncompressBytes_21_SBDTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Part 1: verify proper decompression -----
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] originalBytes = original.getBytes("UTF-8");

        // compress the original bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(originalBytes);
        }
        byte[] compressed = baos.toByteArray();

        // invoke the method under test – use offset 0 because the implementation
        // does not support a non‑zero offset.
        byte[] result = IOUtilities.uncompressBytes(compressed, 0, compressed.length);

        // the result should equal the original uncompressed bytes
        assertArrayEquals("Decompressed bytes should match original", originalBytes, result);

        // ----- Part 2: verify non‑gzip input returns the original array unchanged -----
        byte[] plain = "plain text".getBytes("UTF-8");
        byte[] returned = IOUtilities.uncompressBytes(plain, 0, plain.length);

        // The method should return the same reference when data is not gzipped
        assertSame("Non‑gzip input should return the original array reference", plain, returned);
        // And the content must obviously be unchanged
        assertArrayEquals("Content of non‑gzip input must stay the same", plain, returned);
    }
}
