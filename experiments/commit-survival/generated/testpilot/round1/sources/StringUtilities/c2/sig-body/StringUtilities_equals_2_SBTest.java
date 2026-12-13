package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_equals_2_SBTest {

    @Test
    public void testEquals() {
        // Both null should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // One null, one non‑null should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "test"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("test", null));

        // Empty strings
        assertTrue("Empty strings should be equal", StringUtilities.equals("", ""));
        assertTrue("Empty string vs empty StringBuilder (as CharSequence) should be equal",
                StringUtilities.equals("", new StringBuilder()));

        // Identical content
        assertTrue("Identical literals should be equal", StringUtilities.equals("hello", "hello"));
        assertTrue("Different String objects with same content should be equal",
                StringUtilities.equals(new String("same"), new String("same")));

        // Different content
        assertFalse("Different literals should not be equal", StringUtilities.equals("hello", "world"));
        assertFalse("Case‑sensitive mismatch should not be equal", StringUtilities.equals("abc", "ABC"));
        assertFalse("Whitespace difference should not be equal", StringUtilities.equals("test ", "test"));

        // Using Hamcrest for readability
        assertThat("Hamcrest matcher – equal strings",
                StringUtilities.equals("foo", "foo"), Matchers.is(true));
        assertThat("Hamcrest matcher – unequal strings",
                StringUtilities.equals("foo", "bar"), Matchers.is(false));
    }
}
