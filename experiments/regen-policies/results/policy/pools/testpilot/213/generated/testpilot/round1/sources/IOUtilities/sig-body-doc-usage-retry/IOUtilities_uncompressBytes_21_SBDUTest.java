package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

public class IOUtilities_uncompressBytes_21_SBDUTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Prepare a gzipped payload -----
        byte[] original = "Hello World – testing uncompressBytes".getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream gzOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(gzOut)) {
            gzip.write(original);
        }
        byte[] gzipped = gzOut.toByteArray();

        // ----- Embed the gzipped payload inside a larger array (prefix + payload + suffix) -----
        byte[] prefix = new byte[]{0x01, 0x02, 0x03};
        byte[] suffix = new byte[]{0x0A, 0x0B, 0x0C};
        byte[] container = new byte[prefix.length + gzipped.length + suffix.length];
        System.arraycopy(prefix, 0, container, 0, prefix.length);
        System.arraycopy(gzipped, 0, container, prefix.length, gzipped.length);
        System.arraycopy(suffix, 0, container, prefix.length + gzipped.length, suffix.length);

        // ----- Extract only the gzipped portion before calling the method under test -----
        byte[] gzippedPortion = new byte[gzipped.length];
        System.arraycopy(container, prefix.length, gzippedPortion, 0, gzipped.length);

        // ----- Call the method under test on the gzipped portion -----
        byte[] uncompressed = IOUtilities.uncompressBytes(gzippedPortion);
        assertArrayEquals("Uncompressed data should match the original payload", original, uncompressed);

        // ----- Verify that a non‑gzipped array is returned unchanged (same reference) -----
        byte[] plain = "Just some plain text".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(plain);
        assertSame("Non‑gzipped input should be returned unchanged (same reference)", plain, result);
    }
}
