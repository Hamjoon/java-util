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
        // Both arguments null – should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // One argument null – should not be equal
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals("abc", null));

        // Identical non‑null strings
        assertTrue(StringUtilities.equals("test", "test"));

        // Different strings (case‑sensitive)
        assertFalse(StringUtilities.equals("test", "Test"));

        // Empty strings
        assertTrue(StringUtilities.equals("", ""));

        // Whitespace vs empty string
        assertFalse(StringUtilities.equals(" ", ""));

        // Same content but different String instances
        String s1 = new String("same");
        String s2 = new String("same");
        assertTrue(StringUtilities.equals(s1, s2));

        // Hamcrest style assertions for readability
        assertThat(StringUtilities.equals("foo", "foo"), Matchers.is(true));
        assertThat(StringUtilities.equals("foo", "bar"), Matchers.is(false));
    }
}
