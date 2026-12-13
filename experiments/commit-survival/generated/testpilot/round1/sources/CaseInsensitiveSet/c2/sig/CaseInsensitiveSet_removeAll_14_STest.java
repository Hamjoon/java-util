package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class CaseInsensitiveSet_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a case‑insensitive set with three distinct values
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act: attempt to remove a collection that contains two matching strings
        // (different case) and one non‑string element
        List<Object> toRemove = Arrays.asList("apple", "BANANA", 123);
        boolean changed = set.removeAll(toRemove);

        // Assert: removeAll should report a change
        assertTrue("removeAll should return true when elements are removed", changed);
        // Only "Cherry" should remain
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Remaining element should be 'Cherry'", set.contains("Cherry"));
        // Removing again with a collection that no longer matches should return false
        boolean secondChange = set.removeAll(toRemove);
        assertFalse("removeAll should return false when no elements are removed", secondChange);
        // Removing with an empty collection should also return false and leave the set unchanged
        boolean emptyChange = set.removeAll(Arrays.asList());
        assertFalse("removeAll should return false for an empty collection", emptyChange);
        assertEquals("Set size should remain unchanged after empty removal", 1, set.size());
    }
}
