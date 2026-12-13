package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_16_STest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a source stream with highly compressible data
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        for (int i = 0; i < 10_000; i++) {
            original.write("aaaaaaaaaa".getBytes()); // 10 repeated 'a's per iteration
        }

        // Act: compress the data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Assert: compressed data should be smaller than the original
        assertTrue("Compressed data should be smaller than original",
                compressed.size() < original.size());

        // Assert: decompress and verify the content matches the original
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
        try (GZIPInputStream gis = new GZIPInputStream(bais);
             ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[8192];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }

            assertArrayEquals("Decompressed bytes must equal the original bytes",
                    original.toByteArray(),
                    decompressed.toByteArray());
        }
    }
}
