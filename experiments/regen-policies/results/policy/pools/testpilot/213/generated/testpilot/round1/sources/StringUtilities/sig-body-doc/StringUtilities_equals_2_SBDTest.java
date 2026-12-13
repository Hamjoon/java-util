package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equals_2_SBDTest {

    @Test
    public void testEquals() {
        // both null -> true
        assertTrue("Both null should be equal", StringUtilities.equals((String) null, (String) null));

        // one null, one non‑null -> false
        assertFalse("null vs non‑null should not be equal", StringUtilities.equals(null, "test"));
        assertFalse("non‑null vs null should not be equal", StringUtilities.equals("test", null));

        // empty strings -> true
        assertTrue("Empty strings should be equal", StringUtilities.equals("", ""));

        // same content, different objects -> true
        String a = new String("hello");
        String b = new String("hello");
        assertTrue("Different objects with same content should be equal", StringUtilities.equals(a, b));

        // different content -> false
        assertFalse("Different strings should not be equal", StringUtilities.equals("hello", "world"));

        // case sensitivity -> false when case differs
        assertFalse("Case‑different strings should not be equal", StringUtilities.equals("Hello", "hello"));

        // same reference -> true
        String same = "reference";
        assertTrue("Same reference should be equal", StringUtilities.equals(same, same));
    }
}
