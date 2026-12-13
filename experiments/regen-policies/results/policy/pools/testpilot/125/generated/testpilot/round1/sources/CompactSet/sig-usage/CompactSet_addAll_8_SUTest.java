package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CompactSet#addAll(java.util.Collection)}.
 */
public class CompactSet_addAll_8_SUTest {

    @Test
    public void testAddAll() {
        // --------------------------------------------------------------------
        // 1. Adding a brand‑new collection should return true and populate the set.
        // --------------------------------------------------------------------
        CompactSet<String> set = new CompactSet<>();
        List<String> first = Arrays.asList("a", "b", "c");
        boolean changed = set.addAll(first);
        assertTrue("addAll should report a change when the set was empty", changed);
        assertEquals("Set should contain three elements after first addAll", 3, set.size());
        assertThat("Set should contain exactly the added elements (any order)",
                set, Matchers.containsInAnyOrder("a", "b", "c"));

        // --------------------------------------------------------------------
        // 2. Adding a collection that contains both existing and new elements
        //    should return true and only add the new ones.
        // --------------------------------------------------------------------
        List<String> second = Arrays.asList("b", "d");
        changed = set.addAll(second);
        assertTrue("addAll should report a change when at least one new element is added", changed);
        assertEquals("Set size should increase by one (only 'd' is new)", 4, set.size());
        assertTrue("Set should now contain the newly added element 'd'", set.contains("d"));

        // --------------------------------------------------------------------
        // 3. Adding a collection that is fully contained in the set should return false.
        // --------------------------------------------------------------------
        List<String> third = Arrays.asList("a", "b");
        changed = set.addAll(third);
        assertFalse("addAll should report no change when all elements already exist", changed);
        assertEquals("Set size must remain unchanged when nothing new is added", 4, set.size());

        // --------------------------------------------------------------------
        // 4. Adding a collection that contains null should succeed (CompactSet permits null).
        // --------------------------------------------------------------------
        List<String> fourth = Arrays.asList((String) null);
        changed = set.addAll(fourth);
        assertTrue("addAll should report a change when null is added", changed);
        assertEquals("Set size should increase to include null", 5, set.size());
        assertTrue("Set should contain the null element", set.contains(null));
    }
}
