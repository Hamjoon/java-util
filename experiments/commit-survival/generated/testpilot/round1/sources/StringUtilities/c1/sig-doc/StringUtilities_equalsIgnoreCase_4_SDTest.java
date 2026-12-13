package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCase_4_SDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null and one non‑null should not be equal
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Identical strings, same case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // Identical strings, different case
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hELLo"));

        // Different strings
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // Empty vs non‑empty
        assertFalse(StringUtilities.equalsIgnoreCase("", "a"));

        // Additional verification using Hamcrest matcher
        assertThat(StringUtilities.equalsIgnoreCase("Java", "java"), Matchers.is(true));
    }
}
