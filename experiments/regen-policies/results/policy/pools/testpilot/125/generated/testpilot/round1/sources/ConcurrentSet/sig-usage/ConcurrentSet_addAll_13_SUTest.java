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
public class ConcurrentSet_addAll_13_SUTest {

    @Test
    public void testAddAll() {
        // -----------------------------------------------------------------
        // 1. Adding a non‑empty collection should insert all elements and
        //    return true (the set was modified).
        // -----------------------------------------------------------------
        ConcurrentSet<String> set = new ConcurrentSet<>();
        List<String> firstBatch = Arrays.asList("one", "two", "three");
        boolean changed = set.addAll(firstBatch);
        assertTrue("addAll should report modification when new elements are added", changed);
        assertEquals("Set should contain exactly the added elements", 3, set.size());
        assertTrue(set.containsAll(firstBatch));

        // -----------------------------------------------------------------
        // 2. Adding a collection that contains only elements already present
        //    must not modify the set and must return false.
        // -----------------------------------------------------------------
        List<String> duplicateBatch = Arrays.asList("two", "three");
        changed = set.addAll(duplicateBatch);
        assertFalse("addAll should report no modification when all elements already exist", changed);
        assertEquals("Set size must stay unchanged after adding duplicates", 3, set.size());

        // -----------------------------------------------------------------
        // 3. Adding an empty collection must not modify the set and must
        //    return false.
        // -----------------------------------------------------------------
        changed = set.addAll(Collections.emptyList());
        assertFalse("addAll should report no modification when the collection is empty", changed);
        assertEquals("Set size must stay unchanged after adding an empty collection", 3, set.size());

        // -----------------------------------------------------------------
        // 4. Adding a collection that mixes new and existing elements should
        //    add only the new ones and return true.
        // -----------------------------------------------------------------
        List<String> mixedBatch = Arrays.asList("three", "four", "five");
        changed = set.addAll(mixedBatch);
        assertTrue("addAll should report modification when at least one new element is added", changed);
        assertEquals("Set size must reflect only the newly added elements", 5, set.size());
        assertTrue(set.containsAll(Arrays.asList("one", "two", "three", "four", "five")));
    }
}
