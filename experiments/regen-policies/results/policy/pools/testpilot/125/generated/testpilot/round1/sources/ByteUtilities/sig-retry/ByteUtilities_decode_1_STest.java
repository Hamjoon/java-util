package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ByteUtilities_decode_1_STest {

    @Test
    public void testDecode() {
        // null input should throw NullPointerException (current implementation behavior)
        assertThrows("decode(null) should throw NPE", NullPointerException.class,
                () -> ByteUtilities.decode(null));

        // empty string should return an empty byte array
        assertArrayEquals("decode(\"\") should return empty array", new byte[0], ByteUtilities.decode(""));

        // valid Base64 string – "AQID" is the Base64 representation of {1,2,3}
        byte[] expected = new byte[]{1, 2, 3};
        assertArrayEquals("decode(\"AQID\") should return {1,2,3}", expected, ByteUtilities.decode("AQID"));

        // Base64 strings may contain padding; test with padding characters
        assertArrayEquals("decode(\"AQID==\") should also return {1,2,3}", expected,
                ByteUtilities.decode("AQID=="));

        // Base64 strings may contain line breaks or whitespace – they should be ignored
        assertArrayEquals("decode with whitespace should be tolerant", expected,
                ByteUtilities.decode("AQI D\n"));

        // Invalid Base64 should result in an IllegalArgumentException (or similar)
        try {
            ByteUtilities.decode("!!!invalid!!!");
            fail("Expected an exception for invalid Base64 input");
        } catch (Exception e) {
            // Accept any RuntimeException that indicates a decoding problem
            assertTrue("Exception should be IllegalArgumentException or subclass",
                    e instanceof IllegalArgumentException);
        }
    }
}
