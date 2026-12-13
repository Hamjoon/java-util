package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link CaseInsensitiveSet#clear()} method.
 */
public class CaseInsensitiveSet_clear_15_STest {

    @Test
    public void testClear() {
        // Arrange: create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());

        // Add elements with varying case
        set.add("Hello");
        set.add("World");
        set.add("HELLO"); // duplicate, different case

        // Verify that the set behaved case‑insensitively before clear
        assertEquals(2, set.size());
        assertTrue(set.contains("hello"));
        assertTrue(set.contains("WORLD"));
        assertFalse(set.contains("foo"));

        // Act: clear the set
        set.clear();

        // Assert: the set should be empty and size zero
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("hello"));
        assertFalse(set.contains("world"));

        // Verify that the set can be reused after clear
        set.add("NewElement");
        assertEquals(1, set.size());
        assertTrue(set.contains("newelement"));
        assertFalse(set.isEmpty());

        // Clean up (optional, just to be explicit)
        set.clear();
        assertTrue(set.isEmpty());
    }
}
