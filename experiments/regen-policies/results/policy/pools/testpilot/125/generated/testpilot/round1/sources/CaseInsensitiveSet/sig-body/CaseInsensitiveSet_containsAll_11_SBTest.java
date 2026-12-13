package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_containsAll_11_SBTest {

    @Test
    public void testContainsAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // 1. containsAll should be true when the collection elements are present,
        //    regardless of their case.
        List<String> sameElementsDifferentCase = Arrays.asList("apple", "BANANA", "cHeRrY");
        assertTrue("Set should contain all elements irrespective of case", set.containsAll(sameElementsDifferentCase));

        // 2. containsAll should be false when at least one element is missing.
        List<String> missingElement = Arrays.asList("apple", "Durian");
        assertFalse("Set should not contain a missing element", set.containsAll(missingElement));

        // 3. An empty collection is always considered contained.
        List<String> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // 4. Null handling – if the set does not contain null, containsAll should return false.
        //    (CaseInsensitiveSet does not store null keys; this verifies that behaviour.)
        List<String> containsNull = Arrays.asList("apple", null);
        assertFalse("Set should not report containing null when it does not", set.containsAll(containsNull));

        // 5. When the set itself contains null, containsAll should succeed for a collection with null.
        set.add(null);
        assertTrue("Set now contains null, so containsAll should succeed", set.containsAll(containsNull));
    }
}
