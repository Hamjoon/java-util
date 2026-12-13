package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveSet_size_3_SBTest {

    @Test
    public void testSize() {
        // Create an empty set and verify its size is zero
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a first element and verify size increments
        set.add("Hello");
        assertEquals("After adding one element size should be 1", 1, set.size());

        // Add a second, distinct element
        set.add("world");
        assertEquals("After adding a second distinct element size should be 2", 2, set.size());

        // Adding a case‑insensitive duplicate must NOT increase the size
        set.add("HELLO");
        assertEquals("Adding a case‑insensitive duplicate should not change size", 2, set.size());

        // Removing an element (case‑insensitively) should decrement the size
        set.remove("WORLD");
        assertEquals("After removing an element size should be 1", 1, set.size());

        // Final sanity check: the remaining element is still present
        assertTrue("Set should still contain 'hello' after removal of 'world'", set.contains("hello"));
    }
}
