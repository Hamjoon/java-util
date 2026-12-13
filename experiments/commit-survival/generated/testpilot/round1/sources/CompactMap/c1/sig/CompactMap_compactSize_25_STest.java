package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_compactSize_25_STest {

    /**
     * Subclass that makes the protected {@code compactSize()} method visible for testing.
     */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        public int getCompactSize() {
            return compactSize();
        }
    }

    @Test
    public void testCompactSize() throws Exception {
        // Create a map and populate it with three entries.
        TestCompactMap map = new TestCompactMap();
        map.put("one",   1);
        map.put("two",   2);
        map.put("three", 3);

        // The compact size should initially equal the logical size.
        assertEquals("compactSize should match size after inserts", 3, map.getCompactSize());
        assertEquals("size should be 3 after inserts", 3, map.size());

        // Remove one entry – the logical size shrinks, but the internal storage
        // (and therefore compactSize) stays the same until a compaction occurs.
        map.remove("two");
        assertEquals("compactSize should remain unchanged after a removal", 3, map.getCompactSize());
        assertEquals("size should be 2 after removal", 2, map.size());

        // If the implementation provides a compact() method, invoke it to force
        // the internal structure to shrink.  The method is protected, so we use
        // reflection to call it.
        try {
            java.lang.reflect.Method compactMethod = CompactMap.class.getDeclaredMethod("compact");
            compactMethod.setAccessible(true);
            compactMethod.invoke(map);
        } catch (NoSuchMethodException ignored) {
            // The implementation does not expose a compact() method – the test will
            // simply verify that compactSize still reports the current size.
        }

        // After compaction (or if compaction is not available) the compact size
        // should now be equal to the logical size.
        assertEquals("compactSize should match size after compaction (or when no compaction method exists)",
                     map.size(),
                     map.getCompactSize());
    }
}
