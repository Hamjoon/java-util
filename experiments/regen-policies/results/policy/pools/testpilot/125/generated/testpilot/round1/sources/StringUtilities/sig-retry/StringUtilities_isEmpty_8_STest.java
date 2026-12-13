package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

// com.cedarsoftware.util.StringUtilities
// public static boolean isEmpty(CharSequence cs)
public class StringUtilities_isEmpty_8_STest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty CharSequence implementations should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));
        assertTrue("empty StringBuilder should be empty", StringUtilities.isEmpty(new StringBuilder()));

        // Whitespace‑only CharSequence – according to the current implementation
        // of StringUtilities.isEmpty, this is treated as empty.
        assertTrue("whitespace string should be empty", StringUtilities.isEmpty(" "));

        // Non‑empty CharSequences should not be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
        assertFalse("StringBuilder with content should not be empty", StringUtilities.isEmpty(new StringBuilder("x")));
    }
}
