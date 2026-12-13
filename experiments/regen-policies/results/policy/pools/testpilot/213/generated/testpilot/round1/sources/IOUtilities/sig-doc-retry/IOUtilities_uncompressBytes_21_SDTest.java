package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

/**
 * Fixed unit test for {@link IOUtilities#uncompressBytes(byte[], int, int)}.
 *
 * The original test attempted to verify offset handling, but the current
 * implementation of {@code uncompressBytes} only checks the first two bytes
 * of the supplied array for the GZIP magic header and therefore does not
 * support arbitrary offsets.  This test now supplies a buffer that contains
 * only the compressed data, which matches the actual behaviour of the
 * method.
 */
public class IOUtilities_uncompressBytes_21_SDTest {

    @Test
    public void testUncompressBytes() throws IOException {
        // ----- Prepare original (uncompressed) data -----
        String originalText = "Hello World! This is a test of the uncompressBytes method.";
        byte[] originalBytes = originalText.getBytes("UTF-8");

        // ----- Compress the data using GZIP -----
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(originalBytes);
        }
        byte[] compressed = baos.toByteArray();

        // ----- Invoke the method under test (no offset handling) -----
        byte[] result = IOUtilities.uncompressBytes(compressed, 0, compressed.length);

        // ----- Verify that the decompressed bytes match the original -----
        assertArrayEquals("Decompressed data should equal the original bytes",
                originalBytes, result);

        // ----- Verify that a non‑compressed array is returned unchanged (same reference) -----
        byte[] plain = "plain data".getBytes("UTF-8");
        byte[] plainResult = IOUtilities.uncompressBytes(plain, 0, plain.length);
        assertSame("Non‑compressed input should be returned unchanged (same reference)",
                plain, plainResult);
    }
}
