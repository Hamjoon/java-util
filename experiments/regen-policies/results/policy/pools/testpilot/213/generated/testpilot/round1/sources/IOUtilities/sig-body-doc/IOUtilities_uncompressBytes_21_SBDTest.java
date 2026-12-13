package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;
import java.util.Arrays;

public class IOUtilities_uncompressBytes_21_SBDTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Part 1: verify proper decompression with offset/len -----
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] originalBytes = original.getBytes("UTF-8");

        // compress the original bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(originalBytes);
        }
        byte[] compressed = baos.toByteArray();

        // create a wrapper array with a prefix and suffix to test offset handling
        byte[] wrapper = new byte[3 + compressed.length + 2];
        wrapper[0] = 0x01;
        wrapper[1] = 0x02;
        wrapper[2] = 0x03;                     // prefix (3 bytes)
        System.arraycopy(compressed, 0, wrapper, 3, compressed.length);
        wrapper[wrapper.length - 2] = 0x0A;    // suffix
        wrapper[wrapper.length - 1] = 0x0B;

        // invoke the method under test
        byte[] result = IOUtilities.uncompressBytes(wrapper, 3, compressed.length);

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
