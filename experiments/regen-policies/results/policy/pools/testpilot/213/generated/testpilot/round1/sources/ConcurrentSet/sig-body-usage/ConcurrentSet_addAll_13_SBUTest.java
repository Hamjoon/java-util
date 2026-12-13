package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_addAll_13_SBUTest {

    @Test
    public void testAddAll() {
        // ---------- 1. Adding brand‑new elements ----------
        ConcurrentSet<String> set = new ConcurrentSet<>();
        List<String> firstBatch = Arrays.asList("one", "two", "three");
        boolean changed = set.addAll(firstBatch);
        assertTrue("addAll should return true when new elements are added", changed);
        assertEquals("Set should contain exactly the added elements", 3, set.size());
        assertTrue("Set should contain all elements from the first batch", set.containsAll(firstBatch));

        // ---------- 2. Adding a mix of existing and new elements ----------
        List<String> mixedBatch = Arrays.asList("two", "four", "five");
        changed = set.addAll(mixedBatch);
        assertTrue("addAll should return true when at least one new element is added", changed);
        assertEquals("Set size should reflect only the newly added elements", 5, set.size());
        assertTrue("Set should now contain 'four'", set.contains("four"));
        assertTrue("Set should now contain 'five'", set.contains("five"));
        // Verify that duplicate "two" was not added a second time
        int twoCount = 0;
        for (String s : set) {
            if ("two".equals(s)) twoCount++;
        }
        assertEquals("Duplicate element should not increase count", 1, twoCount);

        // ---------- 3. Adding a collection that is already fully present ----------
        List<String> alreadyPresent = Arrays.asList("one", "two", "three", "four", "five");
        changed = set.addAll(alreadyPresent);
        assertFalse("addAll should return false when no new elements are added", changed);
        assertEquals("Set size must remain unchanged", 5, set.size());

        // ---------- 4. Adding an empty collection ----------
        changed = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false when adding an empty collection", changed);
        assertEquals("Set size must remain unchanged after empty addAll", 5, set.size());

        // ---------- 5. Adding a collection that contains null ----------
        // ConcurrentSet permits null values; behaviour is verified dynamically.
        List<String> withNull = Arrays.asList((String) null, "six");
        boolean nullWasPresentBefore = set.contains(null);
        changed = set.addAll(withNull);
        if (!nullWasPresentBefore) {
            assertTrue("addAll should return true when null is added", changed);
            assertTrue("Set should now contain null", set.contains(null));
        } else {
            // null already present – change depends on whether "six" was new
            assertTrue("addAll should return true when at least one new element is added", changed);
        }
        assertTrue("Set should contain the newly added element 'six'", set.contains("six"));
    }
}
