package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#containsAll(java.util.Collection)}.
 */
public class CaseInsensitiveSet_containsAll_11_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a case‑insensitive set with a few elements.
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");

        // Act & Assert: collection whose elements match case‑insensitively.
        List<String> matching = Arrays.asList("apple", "BANANA");
        assertTrue("Set should contain all elements regardless of case", set.containsAll(matching));

        // Act & Assert: collection containing an element that is not present.
        List<String> nonMatching = Arrays.asList("apple", "Cherry");
        assertFalse("Set should not contain an element that was never added", set.containsAll(nonMatching));

        // Act & Assert: empty collection – should always return true.
        List<String> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // Act & Assert: collection with exact case match.
        List<String> exactCase = Arrays.asList("Apple");
        assertTrue("Set should contain element with exact case", set.containsAll(exactCase));

        // Act & Assert: collection with duplicate elements (different case) – still true.
        List<String> duplicates = Arrays.asList("apple", "APPLE");
        assertTrue("Set should handle duplicate case‑insensitive entries", set.containsAll(duplicates));
    }
}
