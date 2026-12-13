package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_uncompressBytes_21_SDTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Prepare a GZIP‑compressed payload -----
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] originalBytes = original.getBytes(StandardCharsets.UTF_8);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(originalBytes);
        }
        byte[] compressed = baos.toByteArray();

        // ----- Embed the compressed data inside a larger array -----
        int prefix = 5;
        int suffix = 7;
        byte[] wrapper = new byte[prefix + compressed.length + suffix];
        // fill prefix with dummy data
        for (int i = 0; i < prefix; i++) {
            wrapper[i] = (byte) i;
        }
        // copy compressed payload
        System.arraycopy(compressed, 0, wrapper, prefix, compressed.length);
        // fill suffix with dummy data
        for (int i = 0; i < suffix; i++) {
            wrapper[prefix + compressed.length + i] = (byte) (0xFF - i);
        }

        // ----- Invoke the method under test for the compressed case -----
        byte[] result = IOUtilities.uncompressBytes(wrapper, prefix, compressed.length);
        assertArrayEquals("Decompressed bytes should match the original payload",
                originalBytes, result);

        // ----- Test the non‑compressed path -----
        byte[] plain = "plain text".getBytes(StandardCharsets.UTF_8);
        byte[] unchanged = IOUtilities.uncompressBytes(plain, 0, plain.length);
        // The contract says the original array is returned unchanged
        assertSame("When input is not GZIP‑compressed the same array instance must be returned",
                plain, unchanged);
        assertArrayEquals("Content must remain unchanged for non‑compressed input",
                plain, unchanged);
    }
}
