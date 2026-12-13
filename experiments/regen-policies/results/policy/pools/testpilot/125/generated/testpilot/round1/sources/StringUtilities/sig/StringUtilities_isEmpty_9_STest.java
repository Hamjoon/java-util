package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_9_STest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null string should be empty", StringUtilities.isEmpty(null));
        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));
        // whitespace‑only strings are not empty according to the typical implementation
        assertFalse("space should not be empty", StringUtilities.isEmpty(" "));
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
        // other single‑character strings
        assertFalse("newline should not be empty", StringUtilities.isEmpty("\n"));
    }
}
