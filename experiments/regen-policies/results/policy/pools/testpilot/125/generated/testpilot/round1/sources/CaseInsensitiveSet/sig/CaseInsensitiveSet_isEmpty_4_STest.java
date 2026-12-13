package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveSet#isEmpty()}.
 */
public class CaseInsensitiveSet_isEmpty_4_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // The set should report as empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element (case‑insensitive handling is irrelevant for emptiness)
        set.add("Hello");

        // After adding an element the set must no longer be empty
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element
        set.remove("hello"); // removal is case‑insensitive

        // The set should be empty again
        assertTrue("Set should be empty after removing the only element", set.isEmpty());
    }
}
