package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // 1. Collection with the same elements but different case → should be true
        List<String> sameElementsDifferentCase = new ArrayList<>();
        sameElementsDifferentCase.add("apple");
        sameElementsDifferentCase.add("BANANA");
        sameElementsDifferentCase.add("cHeRrY");
        assertTrue("containsAll should be true when collection has same elements in different case",
                set.containsAll(sameElementsDifferentCase));

        // 2. Collection that adds an element not present in the set → should be false
        List<String> withExtraElement = new ArrayList<>(sameElementsDifferentCase);
        withExtraElement.add("Durian");
        assertFalse("containsAll should be false when collection contains an element not in the set",
                set.containsAll(withExtraElement));

        // 3. Collection containing null (set does not contain null) → should be false
        List<String> withNull = new ArrayList<>();
        withNull.add(null);
        assertFalse("containsAll should be false when collection contains null and set does not",
                set.containsAll(withNull));

        // 4. Collection with mixed types (String and non‑String) → should be false
        List<Object> mixedTypes = new ArrayList<>();
        mixedTypes.add("apple");
        mixedTypes.add(123); // Integer, not a String
        assertFalse("containsAll should be false when collection contains an element of a different type",
                set.containsAll(mixedTypes));
    }
}
