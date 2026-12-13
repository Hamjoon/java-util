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

        // The compact size is the internal storage capacity.  It must be at least
        // as large as the logical size, but it is not required to be equal.
        assertTrue("compactSize should be >= size after inserts",
                map.getCompactSize() >= map.size());
        assertEquals("size should be 3 after inserts", 3, map.size());

        // Remember the compact size before removal.
        int compactSizeBeforeRemoval = map.getCompactSize();

        // Remove one entry – the logical size shrinks, but the internal storage
        // (and therefore compactSize) stays the same until a compaction occurs.
        map.remove("two");
        assertEquals("compactSize should remain unchanged after a removal",
                compactSizeBeforeRemoval, map.getCompactSize());
        assertEquals("size should be 2 after removal", 2, map.size());

        // Try to invoke a protected compact() method, if it exists, to force
        // the internal structure to shrink.
        boolean compactSupported = false;
        try {
            java.lang.reflect.Method compactMethod = CompactMap.class.getDeclaredMethod("compact");
            compactMethod.setAccessible(true);
            compactMethod.invoke(map);
            compactSupported = true;
        } catch (NoSuchMethodException ignored) {
            // The implementation does not expose a compact() method – the test will
            // simply verify that compactSize still reports a value >= size.
        }

        // After compaction (or if compaction is not available) the compact size
        // should be at least the logical size.  If compaction was performed we
        // expect the two values to be equal.
        if (compactSupported) {
            assertEquals("compactSize should match size after compaction",
                    map.size(), map.getCompactSize());
        } else {
            assertTrue("compactSize should be >= size after attempted compaction",
                    map.getCompactSize() >= map.size());
        }
    }
}
