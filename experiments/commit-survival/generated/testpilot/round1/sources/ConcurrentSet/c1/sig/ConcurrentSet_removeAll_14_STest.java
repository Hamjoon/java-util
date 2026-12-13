package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#removeAll(java.util.Collection)}.
 */
public class ConcurrentSet_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Setup a set with known elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));

        // 1) Remove a mix of present and absent elements
        List<Integer> mix = Arrays.asList(2, 5);
        boolean changed = set.removeAll(mix);
        assertTrue("removeAll should return true when at least one element is removed", changed);
        assertFalse("Element 2 should have been removed", set.contains(2));
        assertTrue("Elements 1,3,4 should remain", set.containsAll(Arrays.asList(1, 3, 4)));
        assertEquals("Set size should be 3 after removal", 3, set.size());

        // 2) Attempt to remove elements that are not present
        List<Integer> absent = Arrays.asList(6, 7);
        boolean changedAbsent = set.removeAll(absent);
        assertFalse("removeAll should return false when no elements are removed", changedAbsent);
        assertEquals("Set size should stay unchanged when nothing is removed", 3, set.size());

        // 3) Remove with an empty collection
        boolean changedEmpty = set.removeAll(Collections.emptyList());
        assertFalse("removeAll should return false for an empty collection", changedEmpty);
        assertEquals("Set size should remain unchanged after empty removal", 3, set.size());

        // 4) Verify that passing null throws NullPointerException
        try {
            set.removeAll(null);
            fail("removeAll should throw NullPointerException when passed a null collection");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
