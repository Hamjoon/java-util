package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

public class IOUtilities_compressBytes_19_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a source byte array and define an offset/length sub‑range.
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        int offset = 4;                         // start at "quick..."
        int len = source.length - 8;            // exclude first 4 and last 4 bytes

        // Act: compress the sub‑range.
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);

        // Assert: basic sanity checks.
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed result should contain data", compressed.length > 0);
        assertTrue("Compressed data should be smaller than the original sub‑range",
                compressed.length < len);

        // Decompress to verify the content matches the original sub‑range.
        Inflater inflater = new Inflater();
        InflaterInputStream inflaterStream = new InflaterInputStream(
                new ByteArrayInputStream(compressed), inflater);
        byte[] decompressed = new byte[len];
        int totalRead = 0;
        int read;
        while ((read = inflaterStream.read(decompressed, totalRead, len - totalRead)) != -1
                && totalRead < len) {
            totalRead += read;
        }
        inflaterStream.close();

        assertEquals("Decompressed length should equal original length", len, totalRead);
        byte[] expected = Arrays.copyOfRange(source, offset, offset + len);
        assertArrayEquals("Decompressed bytes should equal the original sub‑range", expected, decompressed);
    }
}
