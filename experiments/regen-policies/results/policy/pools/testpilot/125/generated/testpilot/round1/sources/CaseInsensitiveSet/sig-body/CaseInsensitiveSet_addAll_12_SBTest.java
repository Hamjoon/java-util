package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_SBTest {

    @Test
    public void testAddAll() {
        // 1. Add a collection of distinct strings (different cases) to an empty set.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        List<String> firstBatch = Arrays.asList("Apple", "banana", "Cherry");
        boolean changedFirst = set.addAll(firstBatch);
        assertTrue("addAll should report a change when new elements are added", changedFirst);
        assertEquals("Set should contain three elements after first addAll", 3, set.size());
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("BANANA"));
        assertTrue(set.contains("cHeRrY"));

        // 2. Add a collection that contains a new element and a duplicate (case‑insensitive).
        List<String> secondBatch = Arrays.asList("date", "APPLE");
        boolean changedSecond = set.addAll(secondBatch);
        assertTrue("addAll should report a change when at least one new element is added", changedSecond);
        assertEquals("Set should now contain four elements", 4, set.size());
        assertTrue(set.contains("DATE"));
        // duplicate "APPLE" must not create a second entry
        assertEquals("Set size should not increase for duplicate entries", 4, set.size());

        // 3. Add a collection that only contains elements already present (different cases).
        List<String> thirdBatch = Arrays.asList("CHERRY", "banana");
        boolean changedThird = set.addAll(thirdBatch);
        assertFalse("addAll should report no change when all elements already exist", changedThird);
        assertEquals("Set size must remain unchanged when adding only existing elements", 4, set.size());
    }
}
