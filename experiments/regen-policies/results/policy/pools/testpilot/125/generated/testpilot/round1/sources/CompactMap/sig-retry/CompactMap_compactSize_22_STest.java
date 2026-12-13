package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests for the protected {@code compactSize()} method of {@link CompactMap}.
 * The method reports the number of slots currently allocated in the internal
 * storage array.  This value is always greater than or equal to the logical
 * map size returned by {@code size()}.  The test therefore verifies that
 * {@code compactSize()} is never less than {@code size()} under a variety of
 * map mutations.
 */
public class CompactMap_compactSize_22_STest {

    /**
     * Verifies that {@code compactSize()} is always >= {@code size()} for an
     * empty map, after insertions, after removals, after inserting a null value,
     * and after clearing the map.
     */
    @Test
    public void testCompactSizeIsNeverLessThanSize() throws Exception {
        // Create a CompactMap instance
        CompactMap<String, Integer> map = new CompactMap<>();

        // Obtain the protected method via reflection
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);

        // Helper to invoke compactSize and cast to int
        java.util.function.Supplier<Integer> compactSize = () -> {
            try {
                return (Integer) compactSizeMethod.invoke(map);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // 1. Empty map – compactSize should be >= 0 (implementation uses a default
        //    capacity, e.g., 70, so we only assert the lower bound)
        assertEquals(0, map.size());
        assertTrue("compactSize should be >= size for empty map", compactSize.get() >= map.size());

        // 2. Add two entries
        map.put("one", 1);
        map.put("two", 2);
        assertEquals(2, map.size());
        assertTrue("compactSize should be >= size after insertions", compactSize.get() >= map.size());

        // 3. Remove one entry
        map.remove("one");
        assertEquals(1, map.size());
        assertTrue("compactSize should be >= size after removal", compactSize.get() >= map.size());

        // 4. Add an entry with a null value (CompactMap allows null values)
        map.put("nullValue", null);
        assertEquals(2, map.size());
        assertTrue("compactSize should be >= size after adding null value", compactSize.get() >= map.size());

        // 5. Clear the map – both sizes should return to zero again, but compactSize
        //    may still reflect the allocated capacity, so we only check the lower bound.
        map.clear();
        assertEquals(0, map.size());
        assertTrue("compactSize should be >= size after clear", compactSize.get() >= map.size());

        // OPTIONAL: if CompactMap provides a public compact() method that shrinks the
        // internal storage to the exact size, verify that after compacting the two
        // values become equal.
        try {
            Method compactMethod = CompactMap.class.getMethod("compact");
            compactMethod.invoke(map);
            // After compacting an empty map, compactSize should equal size (both zero)
            assertEquals("After compact(), compactSize should equal size", map.size(),
                    compactSize.get().intValue());
        } catch (NoSuchMethodException ignored) {
            // CompactMap does not expose a public compact() method – nothing more to test.
        }
    }
}
