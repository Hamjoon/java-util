package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Deflater;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Fixed test for {@link IOUtilities#uncompressBytes(byte[])}.
 *
 * The original test used the default {@link Deflater} constructor which produces
 * a ZLIB‑wrapped stream (header 0x78 0x9C).  {@code IOUtilities.uncompressBytes}
 * expects a *raw* deflate stream (no ZLIB header), i.e. it creates an
 * {@link java.util.zip.Inflater} with {@code nowrap = true}.  Supplying a
 * ZLIB‑wrapped stream caused the inflater to treat the header as data,
 * resulting in an output that was longer than the original and started with
 * the byte value 120 (0x78).  The test now creates the deflater with
 * {@code nowrap = true} so the compressed data matches the format expected by
 * the utility method.
 */
public class IOUtilities_uncompressBytes_20_STest {

    @Test
    public void testUncompressBytes() throws Exception {
        // Original data to be compressed and later decompressed
        byte[] original = "Hello, world! This is a test of uncompressBytes."
                .getBytes(StandardCharsets.UTF_8);

        // Compress using a *raw* deflate stream (no ZLIB header)
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(original);
        deflater.finish();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            baos.write(buffer, 0, count);
        }
        byte[] compressed = baos.toByteArray();

        // Decompress with the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Verify that the decompressed bytes match the original input
        assertArrayEquals("Uncompressed data should equal the original", original, uncompressed);

        // Sanity check: an empty input should return an empty array (no exception)
        byte[] emptyInput = new byte[0];
        byte[] emptyResult = IOUtilities.uncompressBytes(emptyInput);
        assertArrayEquals("Empty input should yield empty output", emptyInput, emptyResult);
    }
}
