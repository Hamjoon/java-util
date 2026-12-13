package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_equals_1_SDTest {

    @Test
    public void testEquals() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equals(null, null));

        // One null, one non‑null should be false
        assertFalse(StringUtilities.equals(null, "nonnull"));
        assertFalse(StringUtilities.equals("nonnull", null));

        // Equal strings (case‑sensitive) should be true
        assertTrue(StringUtilities.equals("hello", "hello"));

        // Different strings should be false
        assertFalse(StringUtilities.equals("hello", "world"));

        // Case‑sensitivity check
        assertFalse(StringUtilities.equals("Hello", "hello"));

        // Different CharSequence implementations but same content should be true
        CharSequence sb = new StringBuilder("builder");
        CharSequence s = "builder";
        assertTrue(StringUtilities.equals(sb, s));

        // Different lengths should be false
        assertFalse(StringUtilities.equals("short", "longer"));

        // Using Hamcrest for a more expressive assertion
        assertThat(StringUtilities.equals(new StringBuffer("buffer"), "buffer"), Matchers.is(true));
    }
}
