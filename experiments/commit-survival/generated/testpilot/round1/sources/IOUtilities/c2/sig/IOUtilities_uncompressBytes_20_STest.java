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
        // The compressed representation should be smaller for this input (not a strict requirement,
        // but it helps confirm that compression actually took place)
        assertTrue("Compressed data should be smaller than original", compressed.length < originalBytes.length);

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Assert: the uncompressed bytes must be identical to the original payload
        assertNotNull("Uncompressed result should not be null", uncompressed);
        assertArrayEquals("Uncompressed bytes must match the original", originalBytes, uncompressed);
    }
}
