package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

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

        // ----- Embed the compressed data inside a larger buffer to test offset/len handling -----
        byte[] prefix = new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05 };
        byte[] suffix = new byte[] { 0x0A, 0x0B, 0x0C };
        int offset = prefix.length;
        int totalLength = prefix.length + compressed.length + suffix.length;
        byte[] buffer = new byte[totalLength];

        System.arraycopy(prefix, 0, buffer, 0, prefix.length);
        System.arraycopy(compressed, 0, buffer, offset, compressed.length);
        System.arraycopy(suffix, 0, buffer, offset + compressed.length, suffix.length);

        // ----- Invoke the method under test -----
        byte[] result = IOUtilities.uncompressBytes(buffer, offset, compressed.length);

        // ----- Verify that the decompressed bytes match the original -----
        assertArrayEquals("Decompressed data should equal the original bytes", originalBytes, result);

        // ----- Verify that a non‑compressed array is returned unchanged (same reference) -----
        byte[] plain = "plain data".getBytes("UTF-8");
        byte[] plainResult = IOUtilities.uncompressBytes(plain, 0, plain.length);
        assertSame("Non‑compressed input should be returned unchanged (same reference)", plain, plainResult);
    }
}
