package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

/**
 * Tests for {@link CompactSet#isEmpty()}.
 */
public class CompactSet_isEmpty_3_SUTest {

    @Test
    public void testIsEmpty() {
        // A newly created CompactSet should be empty.
        CompactSet<String> set = new CompactSet<>();
        assertTrue("New set must be empty", set.isEmpty());

        // After adding an element it should no longer be empty.
        set.add("first");
        assertFalse("Set with one element must not be empty", set.isEmpty());

        // Removing the only element should make it empty again.
        set.remove("first");
        assertTrue("Set should be empty after removing its only element", set.isEmpty());

        // Adding multiple elements makes it non‑empty.
        set.addAll(Arrays.asList("a", "b", "c"));
        assertFalse("Set with several elements must not be empty", set.isEmpty());

        // clear() empties the set.
        set.clear();
        assertTrue("Set must be empty after clear()", set.isEmpty());

        // Adding null (if supported) should also affect emptiness.
        // CompactSet permits null values; verify behavior.
        set.add(null);
        assertFalse("Set containing null should not be empty", set.isEmpty());
        set.remove(null);
        assertTrue("Set should be empty after removing null", set.isEmpty());
    }
}
