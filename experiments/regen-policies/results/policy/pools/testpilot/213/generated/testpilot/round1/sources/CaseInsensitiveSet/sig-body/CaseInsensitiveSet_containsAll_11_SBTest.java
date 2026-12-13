package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_containsAll_11_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a case‑insensitive set and populate it with mixed‑case entries
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act & Assert: a collection that is fully contained (different cases) should return true
        Collection<String> subset = Arrays.asList("apple", "BANANA");
        assertTrue("Set should contain all elements of subset (case‑insensitive)", set.containsAll(subset));

        // Act & Assert: a collection that contains an element not present should return false
        Collection<String> superset = Arrays.asList("apple", "Durian");
        assertFalse("Set should not contain all elements of superset (Durian missing)", set.containsAll(superset));

        // Act & Assert: an empty collection is always considered contained
        Collection<String> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));
    }
}
