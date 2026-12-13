package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;

public class IOUtilities_compressBytes_19_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare source data
        byte[] source = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        int offset = 4;                         // skip "The "
        int len = source.length - 8;            // skip last " dog"
        byte[] expectedSlice = Arrays.copyOfRange(source, offset, offset + len);

        // Compress the slice
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original slice", compressed.length < expectedSlice.length);

        // Decompress using standard GZIPInputStream (AdjustableGZIPOutputStream writes GZIP format)
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPInputStream gis = new GZIPInputStream(bais)) {
            byte[] buffer = new byte[256];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
        }
        byte[] decompressed = baos.toByteArray();

        // Verify that decompressed data matches the original slice
        assertArrayEquals("Decompressed bytes must equal the original slice", expectedSlice, decompressed);

        // Verify that a null input results in a RuntimeException wrapping a NullPointerException
        boolean exceptionThrown = false;
        try {
            IOUtilities.compressBytes(null, 0, 0);
        } catch (RuntimeException e) {
            exceptionThrown = true;
            assertTrue("Cause should be NullPointerException", e.getCause() instanceof NullPointerException);
        }
        assertTrue("compressBytes(null, ...) should throw RuntimeException", exceptionThrown);
    }
}
