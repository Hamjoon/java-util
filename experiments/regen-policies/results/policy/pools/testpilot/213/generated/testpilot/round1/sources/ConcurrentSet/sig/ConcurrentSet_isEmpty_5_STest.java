package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentSet#isEmpty()}.
 */
public class ConcurrentSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh ConcurrentSet; it should be empty.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify the set is no longer empty.
        set.add("element");
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify the set becomes empty again.
        set.remove("element");
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements, clear the set, and verify emptiness.
        set.add("first");
        set.add("second");
        set.add("third");
        assertFalse("Set should not be empty after adding multiple elements", set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());

        // Verify that isEmpty works correctly when the set contains null (if allowed).
        // ConcurrentSet permits null values; test that behavior.
        set.add(null);
        assertFalse("Set should not be empty after adding null", set.isEmpty());
        set.remove(null);
        assertTrue("Set should be empty after removing null", set.isEmpty());

        // Use Hamcrest matcher as an additional style check.
        assertThat("Hamcrest matcher should confirm emptiness", set.isEmpty(), Matchers.is(true));
    }
}
