package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveSet_clear_15_SBTest {

    @Test
    public void testClear() {
        // Create a new CaseInsensitiveSet and populate it with a few values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue("Set should start empty", set.isEmpty());

        set.add("One");
        set.add("Two");
        // Verify that the set contains the added elements (case‑insensitively)
        assertEquals("Set should contain 2 elements", 2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertFalse(set.contains("three"));

        // Clear the set and verify that it is empty
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
        assertFalse(set.contains("one"));
        assertFalse(set.contains("two"));

        // Clearing an already empty set should be a no‑op and not throw
        set.clear();
        assertTrue("Set should remain empty after second clear()", set.isEmpty());

        // After clearing, the set should still accept new elements
        set.add("Three");
        assertEquals("Set should contain 1 element after adding post‑clear", 1, set.size());
        assertTrue(set.contains("THREE"));
        assertFalse(set.contains("one"));
    }
}
