package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a case‑insensitive set with three distinct values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act 1: remove a collection that contains two matching elements (different cases) and one non‑matching element
        Collection<String> toRemove = Arrays.asList("apple", "BANANA", "Durian");
        boolean changed = set.removeAll(toRemove);

        // Assert 1: the method reports a change, the set size is reduced, and only the untouched element remains
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("Set should contain only one element after removal", 1, set.size());
        assertTrue("Remaining element should be 'Cherry'", set.contains("Cherry"));

        // Act 2: attempt to remove a collection that does not match any remaining elements
        List<String> noMatch = Arrays.asList("durian", "apple");
        boolean unchanged = set.removeAll(noMatch);

        // Assert 2: the method reports no change and the set is unchanged
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Set should still contain 'Cherry'", set.contains("Cherry"));
    }
}
