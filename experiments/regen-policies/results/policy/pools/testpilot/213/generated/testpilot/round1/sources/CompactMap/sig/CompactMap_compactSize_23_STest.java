package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for the protected {@code compactSize()} method of {@link CompactMap}.
 * The method is exposed via a simple subclass that makes the protected
 * method public. The test verifies that the reported compact size always
 * matches the logical size of the map after a series of mutations.
 */
public class CompactMap_compactSize_23_STest {

    /**
     * Subclass that simply exposes the protected {@code compactSize()} method.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        ExposedCompactMap() {
            super();
        }

        ExposedCompactMap(int initialCapacity) {
            super(initialCapacity);
        }

        /** Public wrapper for the protected method under test. */
        public int exposeCompactSize() {
            return compactSize();
        }
    }

    @Test
    public void testCompactSize() {
        // Empty map – compact size should be zero.
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        assertEquals("Compact size of an empty map should be 0", 0, map.exposeCompactSize());

        // Add a few entries and verify compact size matches logical size.
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Compact size should equal the number of entries after puts",
                map.size(), map.exposeCompactSize());

        // Remove one entry – compact size should shrink accordingly.
        map.remove("two");
        assertEquals("Compact size should reflect removal of an entry",
                map.size(), map.exposeCompactSize());

        // Clear the map – compact size returns to zero.
        map.clear();
        assertEquals("Compact size after clear() should be 0", 0, map.exposeCompactSize());

        // Re‑populate with a larger number of entries to ensure the method works
        // after internal resizing.
        for (int i = 0; i < 50; i++) {
            map.put("key" + i, i);
        }
        assertEquals("Compact size should match size after many puts",
                map.size(), map.exposeCompactSize());

        // Remove a subset of entries and verify again.
        for (int i = 0; i < 20; i++) {
            map.remove("key" + i);
        }
        assertEquals("Compact size should match size after removals",
                map.size(), map.exposeCompactSize());
    }
}
