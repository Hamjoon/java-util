package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_SBTest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both arguments null – should be true
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One argument null – should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("test", null));

        // Simple case‑insensitive matches, with and without surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  Hello  ", "hello"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tHeLLo\n", "  hELLo  "));

        // Mismatching strings
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello ", "Helloo"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", " Hell"));

        // Empty strings and strings that become empty after trim
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("", ""));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   ", ""));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\n\t", "   "));

        // Demonstrate Hamcrest matchers
        assertThat(StringUtilities.equalsIgnoreCaseWithTrim("  FooBar  ", "foobar"), Matchers.is(true));
        assertThat(StringUtilities.equalsIgnoreCaseWithTrim("Foo", "Bar"), Matchers.is(false));
    }
}
