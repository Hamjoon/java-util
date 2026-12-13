package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

public class IOUtilities_uncompressBytes_21_SBDTest {

    @Test
    public void testUncompressBytes() throws IOException {
        // ----- Prepare a GZIP‑compressed payload -----
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] originalBytes = original.getBytes("UTF-8");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(originalBytes);
        }
        byte[] compressed = baos.toByteArray();

        // ----- Embed the compressed payload inside a larger array -----
        byte[] prefix = new byte[] {0x01, 0x02, 0x03};
        byte[] suffix = new byte[] {0x0A, 0x0B, 0x0C};

        byte[] combined = new byte[prefix.length + compressed.length + suffix.length];
        System.arraycopy(prefix, 0, combined, 0, prefix.length);
        System.arraycopy(compressed, 0, combined, prefix.length, compressed.length);
        System.arraycopy(suffix, 0, combined, prefix.length + compressed.length, suffix.length);

        // ----- Extract only the compressed region and invoke the method under test -----
        byte[] compressedRegion = new byte[compressed.length];
        System.arraycopy(combined, prefix.length, compressedRegion, 0, compressed.length);

        byte[] result = IOUtilities.uncompressBytes(compressedRegion);
        assertArrayEquals("Decompressed bytes should match the original payload",
                originalBytes, result);

        // ----- Verify behaviour when the input is NOT GZIP‑compressed -----
        byte[] plain = "plain text".getBytes("UTF-8");
        byte[] plainResult = IOUtilities.uncompressBytes(plain);
        // The method should return the original array instance unchanged
        assertSame("Non‑compressed input should be returned unchanged", plain, plainResult);
        // And the content must obviously still match
        assertArrayEquals("Content of non‑compressed input must remain identical",
                plain, plainResult);
    }
}
