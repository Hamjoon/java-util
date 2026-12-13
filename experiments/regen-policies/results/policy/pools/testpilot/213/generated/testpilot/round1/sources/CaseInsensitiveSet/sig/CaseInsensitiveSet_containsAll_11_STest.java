package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Arrange: create a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act & Assert: collection with matching elements in different cases → true
        List<String> matching = Arrays.asList("apple", "BANANA");
        assertTrue("Set should contain all elements regardless of case", set.containsAll(matching));

        // Act & Assert: collection containing an element not present in the set → false
        List<String> nonMatching = Arrays.asList("apple", "Durian");
        assertFalse("Set should not contain an element that was never added", set.containsAll(nonMatching));

        // Act & Assert: empty collection should always return true
        List<Object> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // Act & Assert: collection with a non‑String element should result in false
        List<Object> mixedTypes = Arrays.asList("apple", 42);
        assertFalse("Set should not claim to contain a non‑String element", set.containsAll(mixedTypes));
    }
}
