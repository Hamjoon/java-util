package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CompactSet#addAll(java.util.Collection)}.
 */
public class CompactSet_addAll_8_SBTest {

    @Test
    public void testAddAll() {
        // Create a CompactSet with an initial element.
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);

        // 1) Adding a collection with new elements should return true and insert them.
        List<Integer> newElements = Arrays.asList(2, 3, 4);
        boolean addedNew = set.addAll(newElements);
        assertTrue("addAll should return true when new elements are added", addedNew);
        // Verify the set now contains all expected elements (order is irrelevant).
        assertThat(set, Matchers.containsInAnyOrder(1, 2, 3, 4));

        // 2) Adding a collection that only contains elements already present should return false
        // and leave the set unchanged.
        List<Integer> duplicateElements = Arrays.asList(2, 3);
        boolean addedDup = set.addAll(duplicateElements);
        assertFalse("addAll should return false when no new elements are added", addedDup);
        // Size must remain the same and contents unchanged.
        assertEquals("Set size should remain unchanged after adding only duplicates", 4, set.size());
        assertThat(set, Matchers.containsInAnyOrder(1, 2, 3, 4));

        // 3) Adding an empty collection should also return false and not modify the set.
        boolean addedEmpty = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the supplied collection is empty", addedEmpty);
        assertEquals("Set size should remain unchanged after adding an empty collection", 4, set.size());
    }
}
