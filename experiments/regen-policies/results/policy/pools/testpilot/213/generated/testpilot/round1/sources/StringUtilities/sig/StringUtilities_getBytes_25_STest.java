package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_STest {

    @Test
    public void testGetBytes() throws Exception {
        // Arrange
        String original = "café \u00A9 \uD83D\uDE00"; // includes latin-1, copyright, emoji
        String encoding = "UTF-8";

        // Act
        byte[] expected = original.getBytes(encoding);
        byte[] actual   = StringUtilities.getBytes(original, encoding);

        // Assert
        assertArrayEquals("Byte arrays should be identical for UTF-8 encoding", expected, actual);

        // Additional sanity checks
        assertNotNull("Result should not be null for non‑null input", actual);
        assertEquals("Length of result should match expected length", expected.length, actual.length);
    }
}
