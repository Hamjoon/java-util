package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_addAll_13_SBTest {

    @Test
    public void testAddAll() {
        // Create a ConcurrentSet with some initial elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // 1) Adding a collection that contains new and duplicate elements
        List<Integer> mixed = Arrays.asList(3, 4, 5); // 3 already present, 4 & 5 are new
        boolean changed = set.addAll(mixed);
        assertTrue("addAll should return true when at least one new element is added", changed);
        // Verify that the set now contains all expected elements and no duplicates
        Set<Integer> expectedAfterMixed = new HashSet<>(Arrays.asList(1, 2, 3, 4, 5));
        assertEquals("Set should contain the union of original and new elements", expectedAfterMixed, new HashSet<>(set));

        // 2) Adding a collection that is entirely duplicate
        List<Integer> duplicatesOnly = Arrays.asList(1, 2, 3);
        changed = set.addAll(duplicatesOnly);
        assertFalse("addAll should return false when no new elements are added", changed);
        // The set should remain unchanged
        assertEquals("Set should remain unchanged after adding only duplicates", expectedAfterMixed, new HashSet<>(set));

        // 3) Adding an empty collection
        List<Integer> empty = Collections.emptyList();
        changed = set.addAll(empty);
        assertFalse("addAll should return false when the collection is empty", changed);
        // The set should still be unchanged
        assertEquals("Set should remain unchanged after adding an empty collection", expectedAfterMixed, new HashSet<>(set));
    }
}
