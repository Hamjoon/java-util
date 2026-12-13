package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_createUtf8String_26_SBDTest {

    @Test
    public void testCreateUtf8String() throws Exception {
        // Normal string with ASCII and non‑ASCII characters
        String original = "Hello, 世界 🌍!";
        byte[] utf8Bytes = original.getBytes("UTF-8");
        String result = StringUtilities.createUtf8String(utf8Bytes);
        assertEquals("The UTF‑8 conversion should preserve the original characters", original, result);

        // Empty byte array should yield an empty string
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.createUtf8String(empty);
        assertThat(emptyResult, Matchers.emptyString());

        // Verify that the method does not return the same instance as the empty string literal
        assertNotSame("A new String instance should be created for an empty byte array", emptyResult, "");
    }
}
