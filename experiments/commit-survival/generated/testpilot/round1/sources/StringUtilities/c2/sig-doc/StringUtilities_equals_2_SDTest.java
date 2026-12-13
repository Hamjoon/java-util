package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_2_SDTest {

    @Test
    public void testEquals() {
        // both null should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equals(null, null));

        // one null, one non‑null should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equals(null, "test"));
        assertFalse("non‑null vs null should be false", StringUtilities.equals("test", null));

        // identical strings (same reference) should be true
        String s1 = "hello";
        String s2 = s1;
        assertTrue("Same reference strings should be equal", StringUtilities.equals(s1, s2));

        // equal content but different objects should be true
        String a = new String("world");
        String b = new String("world");
        assertTrue("Different objects with same content should be equal", StringUtilities.equals(a, b));

        // different strings should be false
        assertFalse("Different strings should not be equal", StringUtilities.equals("foo", "bar"));

        // empty strings should be true
        assertTrue("Two empty strings should be equal", StringUtilities.equals("", ""));

        // case sensitivity check
        assertFalse("Case‑sensitive comparison should be false", StringUtilities.equals("Case", "case"));
    }
}
