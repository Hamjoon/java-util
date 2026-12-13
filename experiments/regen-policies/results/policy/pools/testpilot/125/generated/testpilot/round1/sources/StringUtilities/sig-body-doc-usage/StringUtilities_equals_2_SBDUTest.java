package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBDUTest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // one null, one non‑null -> false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "text"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("text", null));

        // identical strings -> true
        assertTrue("Identical strings should be equal", StringUtilities.equals("hello", "hello"));
        assertTrue("Empty strings should be equal", StringUtilities.equals("", ""));

        // different strings -> false
        assertFalse("Different strings should not be equal", StringUtilities.equals("hello", "world"));
        assertFalse("Case‑sensitive comparison should fail on different case", StringUtilities.equals("Hello", "hello"));
        assertFalse("Trailing spaces matter in case‑sensitive compare", StringUtilities.equals("text ", "text"));
    }
}
