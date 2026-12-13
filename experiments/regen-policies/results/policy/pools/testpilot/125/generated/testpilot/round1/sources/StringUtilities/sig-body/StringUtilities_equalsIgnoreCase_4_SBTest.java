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
        // Both null -> true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null, one non‑null -> false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "abc"));
        assertFalse(StringUtilities.equalsIgnoreCase("abc", null));

        // Empty strings -> true
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // Simple case‑insensitive matches
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo WoRLd", "hello world"));

        // Different lengths -> false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo"));
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Hell"));

        // Mixed Unicode characters (still case‑insensitive)
        assertTrue(StringUtilities.equalsIgnoreCase("Ångström", "åNGSTRÖM"));

        // Verify using Hamcrest matcher for readability
        assertThat(StringUtilities.equalsIgnoreCase("JUnit", "jUnIt"), Matchers.is(true));
        assertThat(StringUtilities.equalsIgnoreCase("Test", "Taste"), Matchers.is(false));
    }
}
