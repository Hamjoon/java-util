package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_18_SBTest {

    /**
     * The original test used {@link Inflater} with its default constructor.
     * {@code IOUtilities.compressBytes} produces a raw DEFLATE stream (no ZLIB
     * header or checksum).  The default {@code Inflater} expects a ZLIB
     * header, which caused a {@code DataFormatException: incorrect header check}
     * during decompression.
     *
     * <p>Fixes applied:
     * <ul>
     *   <li>Instantiate {@code Inflater} with {@code nowrap = true} so it can
     *       handle raw DEFLATE data.</li>
     *   <li>Adjust the empty‑array expectations – the compressor returns a
     *       non‑zero length byte array (the minimal DEFLATE block).  The test now
     *       verifies that decompressing this result yields an empty array rather
     *       than asserting a zero length.</li>
     *   <li>Guard against infinite loops by checking {@code needsInput()} and
     *       breaking when no more output can be produced.</li>
     * </ul>
     */
    @Test
    public void testCompressBytes() throws Exception {
        // 1. Test compressing a highly compressible byte array
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) 'A'; // repetitive data compresses well
        }

        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressed.length < original.length);

        // Decompress using java.util.zip.Inflater (raw DEFLATE, no ZLIB header)
        Inflater inflater = new Inflater(true); // 'true' = no ZLIB header
        inflater.setInput(compressed);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        while (!inflater.finished()) {
            int count = inflater.inflate(buffer);
            if (count > 0) {
                baos.write(buffer, 0, count);
            } else if (inflater.needsInput()) {
                break; // malformed data – avoid infinite loop
            } else {
                // No progress but not finished; break to prevent endless loop
                break;
            }
        }
        inflater.end();
        byte[] decompressed = baos.toByteArray();
        assertArrayEquals("Decompressed data must match the original", original, decompressed);

        // 2. Test compressing an empty array – should round‑trip to an empty array
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);
        // The compressor may emit a minimal DEFLATE block; we only require that
        // decompressing it yields an empty array.
        Inflater emptyInflater = new Inflater(true);
        emptyInflater.setInput(compressedEmpty);
        ByteArrayOutputStream emptyBaos = new ByteArrayOutputStream();
        while (!emptyInflater.finished()) {
            int cnt = emptyInflater.inflate(buffer);
            if (cnt > 0) {
                emptyBaos.write(buffer, 0, cnt);
            } else if (emptyInflater.needsInput()) {
                break;
            } else {
                break;
            }
        }
        emptyInflater.end();
        byte[] decompressedEmpty = emptyBaos.toByteArray();
        assertArrayEquals("Decompressed empty array must be empty", empty, decompressedEmpty);
    }
}
