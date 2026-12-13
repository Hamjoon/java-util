package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * @see StringUtilities#equalsIgnoreCase(CharSequence, CharSequence)
 */
public class StringUtilities_equalsIgnoreCase_4_SDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both arguments null – should be considered equal
        assertTrue("Both null should be equal", StringUtilities.equalsIgnoreCase(null, null));

        // One argument null – should be false
        assertFalse("null vs non‑null should be false", StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse("non‑null vs null should be false", StringUtilities.equalsIgnoreCase("test", null));

        // Identical strings (same case)
        assertTrue("Identical strings should be equal", StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // Identical strings (different case)
        assertTrue("Case‑insensitive match should be true", StringUtilities.equalsIgnoreCase("Hello", "heLLo"));

        // Different strings
        assertFalse("Different strings should be false", StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Empty strings
        assertTrue("Two empty strings should be equal", StringUtilities.equalsIgnoreCase("", ""));

        // Empty vs non‑empty
        assertFalse("Empty vs non‑empty should be false", StringUtilities.equalsIgnoreCase("", "a"));

        // Strings with leading/trailing whitespace
        assertTrue("Whitespace should be compared normally", StringUtilities.equalsIgnoreCase("  abc  ", "  ABC  "));

        // Different lengths
        assertFalse("Different lengths should be false", StringUtilities.equalsIgnoreCase("abc", "ab"));
    }
}
