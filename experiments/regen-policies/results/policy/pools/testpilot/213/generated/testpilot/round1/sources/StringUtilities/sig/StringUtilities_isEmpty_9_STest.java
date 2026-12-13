package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.StringUtilities
// public static boolean isEmpty(String s)
public class StringUtilities_isEmpty_9_STest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null string should be empty", StringUtilities.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // whitespace is not empty
        assertFalse("string with a space should not be empty", StringUtilities.isEmpty(" "));

        // typical non‑empty string
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));

        // the literal text \"null\" is not empty
        assertFalse("string \"null\" should not be empty", StringUtilities.isEmpty("null"));
    }
}
