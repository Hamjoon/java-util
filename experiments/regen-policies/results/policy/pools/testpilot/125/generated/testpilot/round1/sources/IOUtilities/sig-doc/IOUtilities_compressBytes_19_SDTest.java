package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.GZIPInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

public class IOUtilities_compressBytes_19_SDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a source array with a recognizable pattern (highly compressible)
        byte[] source = new byte[1024];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i % 4); // repeating 0,1,2,3 pattern
        }

        // Define a sub‑range to compress
        int offset = 100;
        int len = 500;
        byte[] expected = Arrays.copyOfRange(source, offset, offset + len);

        // Perform compression on the sub‑range
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);

        // Basic sanity checks
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than the original sub‑range",
                compressed.length > 0 && compressed.length < len);

        // Decompress the result to verify integrity
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        GZIPInputStream gis = new GZIPInputStream(bais);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        byte[] buffer = new byte[256];
        int read;
        while ((read = gis.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }
        gis.close();

        byte[] decompressed = baos.toByteArray();

        // Verify that decompressed bytes exactly match the original sub‑range
        assertArrayEquals("Decompressed bytes must equal the original sub‑range", expected, decompressed);

        // Additionally verify that compressing the whole array yields a result that decompresses correctly
        byte[] wholeCompressed = IOUtilities.compressBytes(source, 0, source.length);
        assertNotNull("Whole‑array compression should not be null", wholeCompressed);

        ByteArrayInputStream wholeBais = new ByteArrayInputStream(wholeCompressed);
        GZIPInputStream wholeGis = new GZIPInputStream(wholeBais);
        ByteArrayOutputStream wholeBaos = new ByteArrayOutputStream();

        while ((read = wholeGis.read(buffer)) != -1) {
            wholeBaos.write(buffer, 0, read);
        }
        wholeGis.close();

        byte[] wholeDecompressed = wholeBaos.toByteArray();
        assertArrayEquals("Decompressed whole array must equal the original array", source, wholeDecompressed);
    }
}
