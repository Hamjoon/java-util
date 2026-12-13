package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_4_SBTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null should be considered equal
        assertTrue("Both null should return true", StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null should be false
        assertFalse("null vs non‑null should return false", StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse("non‑null vs null should return false", StringUtilities.equalsIgnoreCase("test", null));

        // Identical strings, same case
        assertTrue("Exact same strings should be equal", StringUtilities.equalsIgnoreCase("HelloWorld", "HelloWorld"));

        // Identical strings, different case
        assertTrue("Case‑insensitive match should be true", StringUtilities.equalsIgnoreCase("HelloWorld", "helloworld"));
        assertTrue("Mixed case should be equal", StringUtilities.equalsIgnoreCase("HeLLoWoRLd", "hElLoWoRlD"));

        // Different strings
        assertFalse("Different strings should be false", StringUtilities.equalsIgnoreCase("Hello", "World"));
        assertFalse("Strings with same length but different chars should be false", StringUtilities.equalsIgnoreCase("abcde", "abCdf"));

        // Empty strings
        assertTrue("Two empty strings should be equal", StringUtilities.equalsIgnoreCase("", ""));
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equalsIgnoreCase("", "nonempty"));
        assertFalse("Non‑empty vs empty should be false", StringUtilities.equalsIgnoreCase("nonempty", ""));

        // Unicode case handling (Latin characters with accents)
        assertTrue("Unicode case‑insensitive match should be true", StringUtilities.equalsIgnoreCase("café", "CAFÉ"));
    }
}
