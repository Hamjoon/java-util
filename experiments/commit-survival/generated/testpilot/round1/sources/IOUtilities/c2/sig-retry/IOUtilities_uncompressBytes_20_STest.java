package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[])}.
 *
 * The test creates a known byte array, compresses it using the companion
 * {@code compressBytes} method (which is part of the same utility class), and
 * then verifies that {@code uncompressBytes} correctly restores the original
 * data.
 *
 * The original test also asserted that the compressed representation must be
 * smaller than the original payload.  This is not guaranteed for short or
 * already‑compressed data, and caused the test to fail.  The assertion has been
 * removed; we now only verify that compression produces a non‑null result and
 * that decompression restores the original bytes.
 */
public class IOUtilities_uncompressBytes_20_STest {

    @Test
    public void testUncompressBytes() {
        // Arrange: a sample payload with a mix of characters to ensure non‑trivial compression
        String originalString = "The quick brown fox jumps over the lazy dog 1234567890 !@#$%^&*()_+-=[]{}|;:',.<>/?";
        byte[] originalBytes = originalString.getBytes(StandardCharsets.UTF_8);

        // Act: compress using the utility's compress method, then uncompress
        byte[] compressed = IOUtilities.compressBytes(originalBytes);
        assertNotNull("Compressed data should not be null", compressed);

        // The compressed representation may or may not be smaller; we no longer assert on size.
        // However, we can log the sizes for diagnostic purposes (optional).
        // System.out.println("Original length: " + originalBytes.length + ", compressed length: " + compressed.length);

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Assert: the uncompressed bytes must be identical to the original payload
        assertNotNull("Uncompressed result should not be null", uncompressed);
        assertArrayEquals("Uncompressed bytes must match the original", originalBytes, uncompressed);
    }
}
