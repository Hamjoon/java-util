package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_19_SUTest {

    @Test
    public void testCompressBytes() throws Exception {
        // Arrange: a known source string and a slice of it
        String source = "The quick brown fox jumps over the lazy dog";
        byte[] full = source.getBytes(StandardCharsets.UTF_8);
        int offset = 10;               // start of "brown fox"
        int len = 9;                   // length of "brown fox"
        byte[] expectedSlice = new byte[len];
        System.arraycopy(full, offset, expectedSlice, 0, len);

        // Act: compress only the slice using the offset/len overload
        byte[] compressed = IOUtilities.compressBytes(full, offset, len);
        // Uncompress the result to verify round‑trip correctness
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Assert: the uncompressed bytes equal the original slice
        assertArrayEquals("Uncompressed data should match the original slice",
                expectedSlice, uncompressed);

        // NOTE: For very small inputs compression can increase size.
        // The important guarantee is that the data round‑trips correctly,
        // so we no longer assert on the compressed size.
    }
}
