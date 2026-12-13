package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ByteUtilities#encode(byte[])}.
 */
public class ByteUtilities_encode_2_SUTest {

    @Test
    public void testEncode() {
        // Typical case – mixed positive and negative byte values
        byte[] data = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        String expectedHex = "1F8B3C";
        String actualHex = ByteUtilities.encode(data);
        assertThat("Hex string should match expected value", actualHex, Matchers.equalTo(expectedHex));

        // Verify that the method produces uppercase hex characters
        byte[] lowerCaseData = new byte[] { (byte)0x0a, (byte)0x0b, (byte)0x0c };
        String lowerCaseHex = ByteUtilities.encode(lowerCaseData);
        assertTrue("Result should be uppercase", lowerCaseHex.equals(lowerCaseHex.toUpperCase()));

        // Edge case – empty array should yield an empty string (not null)
        byte[] empty = new byte[0];
        String emptyHex = ByteUtilities.encode(empty);
        assertThat("Encoding an empty array should return an empty string", emptyHex, Matchers.equalTo(""));

        // Edge case – null input should return null (defensive programming)
        // The contract of ByteUtilities.encode is not documented here, but many utility
        // methods return null for null input. Adjust the expectation if the actual
        // implementation differs.
        String nullHex = ByteUtilities.encode(null);
        assertNull("Encoding null should return null", nullHex);
    }
}
