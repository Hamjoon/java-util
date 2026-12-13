package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link CaseInsensitiveSet#containsAll(Collection)}.
 */
public class CaseInsensitiveSet_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Arrange: a case‑insensitive set with three distinct values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act & Assert: collection whose elements match (ignoring case) → true
        Collection<String> matching = Arrays.asList("apple", "BANANA");
        assertTrue("Set should contain all elements of matching collection (case‑insensitive)",
                set.containsAll(matching));

        // Act & Assert: collection with one non‑matching element → false
        Collection<String> nonMatching = Arrays.asList("apple", "Durian");
        assertFalse("Set should not contain all elements when a non‑present element is included",
                set.containsAll(nonMatching));

        // Act & Assert: empty collection is always considered contained → true
        Collection<String> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection",
                set.containsAll(empty));

        // Act & Assert: collection that contains a duplicate of an existing element → true
        Collection<String> duplicate = Arrays.asList("CHERRY", "cherry");
        assertTrue("Set should treat duplicates as present (case‑insensitive)",
                set.containsAll(duplicate));
    }
}
