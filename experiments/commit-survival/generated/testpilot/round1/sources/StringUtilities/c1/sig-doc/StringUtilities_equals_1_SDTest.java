package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_equals_1_SDTest {

    @Test
    public void testEquals() {
        // Both arguments null – should be true
        assertTrue(StringUtilities.equals(null, null));

        // One argument null – should be false
        assertFalse(StringUtilities.equals(null, "abc"));
        assertFalse(StringUtilities.equals(new StringBuilder("abc"), null));

        // Equal content, different CharSequence implementations
        assertTrue(StringUtilities.equals("hello", "hello"));
        assertTrue(StringUtilities.equals(new StringBuilder("hello"), "hello"));
        assertTrue(StringUtilities.equals("hello", new StringBuffer("hello")));
        assertTrue(StringUtilities.equals(new StringBuilder("hello"), new StringBuffer("hello")));

        // Different content – case‑sensitive
        assertFalse(StringUtilities.equals("hello", "Hello"));
        assertFalse(StringUtilities.equals("hello", "helloo"));
        assertFalse(StringUtilities.equals(new StringBuilder("hello"), "hell"));
        assertFalse(StringUtilities.equals(new StringBuilder("hello"), new StringBuffer("hell")));

        // Empty sequences
        assertTrue(StringUtilities.equals("", ""));
        assertTrue(StringUtilities.equals(new StringBuilder(""), new StringBuffer("")));

        // Hamcrest style assertions for readability
        assertThat(StringUtilities.equals("abc", "abc"), Matchers.is(true));
        assertThat(StringUtilities.equals("abc", "ABC"), Matchers.is(false));
    }
}
