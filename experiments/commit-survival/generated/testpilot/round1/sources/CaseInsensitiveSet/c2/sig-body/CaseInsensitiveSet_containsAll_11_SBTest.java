package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link CaseInsensitiveSet#containsAll(java.util.Collection)}.
 */
public class CaseInsensitiveSet_containsAll_11_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a case‑insensitive set with two elements.
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");

        // Act & Assert: collection whose elements match case‑insensitively → true.
        List<String> matching = Arrays.asList("apple", "BANANA");
        assertTrue("Set should contain all elements regardless of case", set.containsAll(matching));

        // Act & Assert: collection with a non‑present element → false.
        List<String> nonMatching = Arrays.asList("apple", "Cherry");
        assertFalse("Set should not contain an element that was never added", set.containsAll(nonMatching));

        // Act & Assert: collection mixing a matching string and a different type → false.
        List<Object> mixedTypes = new ArrayList<>();
        mixedTypes.add("apple");
        mixedTypes.add(42); // integer not present in the set
        assertFalse("Set should return false when any element (including different types) is missing", set.containsAll(mixedTypes));

        // Act & Assert: empty collection should always return true.
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(Collections.emptyList()));
    }
}
