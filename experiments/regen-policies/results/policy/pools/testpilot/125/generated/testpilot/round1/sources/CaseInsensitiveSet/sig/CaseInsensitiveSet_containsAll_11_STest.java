package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Prepare a case‑insensitive set with a few elements.
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // 1. All elements present, but with different capitalisation → should be true.
        List<String> mixedCase = Arrays.asList("apple", "BANANA", "cHeRrY");
        assertTrue("containsAll should be true for case‑insensitive matches", set.containsAll(mixedCase));

        // 2. Collection contains an element that the set does not have → should be false.
        List<String> withExtra = Arrays.asList("apple", "banana", "date");
        assertFalse("containsAll should be false when collection has an element not present", set.containsAll(withExtra));

        // 3. Collection contains null (set does not contain null) → should be false.
        List<String> withNull = Arrays.asList("apple", null);
        assertFalse("containsAll should be false when collection contains null not in set", set.containsAll(withNull));

        // 4. Empty collection → should always be true.
        List<String> empty = Collections.emptyList();
        assertTrue("containsAll should be true for an empty collection", set.containsAll(empty));
    }
}
