package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#addAll(java.util.Collection)}.
 */
public class ConcurrentSet_addAll_13_STest {

    @Test
    public void testAddAll() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // 1. Adding a collection of new elements should change the set and return true
        List<String> first = Arrays.asList("a", "b", "c");
        boolean changed = set.addAll(first);
        assertTrue("addAll should return true when the set is modified", changed);
        assertEquals("Set should contain three elements after first addAll", 3, set.size());
        assertTrue("Set should contain all elements from the first collection", set.containsAll(first));

        // 2. Adding a collection that contains both existing and new elements
        List<String> second = Arrays.asList("b", "c", "d");
        changed = set.addAll(second);
        assertTrue("addAll should return true when at least one new element is added", changed);
        assertEquals("Set should now contain four distinct elements", 4, set.size());
        assertTrue("Set should contain the newly added element 'd'", set.contains("d"));

        // 3. Adding a collection that contains only elements already present
        List<String> third = Arrays.asList("a", "b");
        changed = set.addAll(third);
        assertFalse("addAll should return false when no new elements are added", changed);
        assertEquals("Set size should remain unchanged when adding only duplicates", 4, set.size());

        // 4. Adding an empty collection should not modify the set
        List<String> empty = Collections.emptyList();
        changed = set.addAll(empty);
        assertFalse("addAll should return false when adding an empty collection", changed);
        assertEquals("Set size should remain unchanged after adding empty collection", 4, set.size());

        // 5. Adding a null collection should throw NullPointerException
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
