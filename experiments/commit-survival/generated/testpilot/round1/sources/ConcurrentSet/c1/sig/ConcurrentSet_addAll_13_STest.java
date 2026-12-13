package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#addAll(java.util.Collection)}.
 */
public class ConcurrentSet_addAll_13_STest {

    @Test
    public void testAddAll() {
        // Create an empty ConcurrentSet
        ConcurrentSet<Integer> set = new ConcurrentSet<>();

        // 1. Adding a collection of new elements should change the set and return true
        List<Integer> first = Arrays.asList(1, 2, 3);
        boolean changed = set.addAll(first);
        assertTrue("addAll should return true when the set is modified", changed);
        assertEquals("Set size should reflect added elements", 3, set.size());
        assertTrue("Set should contain all elements from the first collection", set.containsAll(first));

        // 2. Adding a collection with some existing and some new elements
        List<Integer> second = Arrays.asList(3, 4, 5);
        changed = set.addAll(second);
        assertTrue("addAll should return true when at least one new element is added", changed);
        assertEquals("Set size should be 5 after adding 4 and 5", 5, set.size());
        assertTrue("Set should contain all elements after second addAll",
                set.containsAll(Arrays.asList(1, 2, 3, 4, 5)));

        // 3. Adding a collection that contains only elements already present
        List<Integer> third = Arrays.asList(1, 2);
        changed = set.addAll(third);
        assertFalse("addAll should return false when no new elements are added", changed);
        assertEquals("Set size should remain unchanged when adding only duplicates", 5, set.size());

        // 4. Adding a null collection should throw NullPointerException
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
