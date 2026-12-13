package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#merge(Object, Object, BiFunction)}.
 */
public class AbstractConcurrentNullSafeMap_merge_21_SBUTest {

    @Test
    public void testMerge() {
        // Use the concrete implementation provided by the library.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // --------------------------------------------------------------------
        // 1. Merge on an existing key – the remapping function should be applied.
        // --------------------------------------------------------------------
        map.put("a", 1);
        Integer mergedA = map.merge("a", 5, Integer::sum);
        assertEquals(Integer.valueOf(6), mergedA);
        assertEquals(Integer.valueOf(6), map.get("a"));

        // --------------------------------------------------------------------
        // 2. Merge on a missing key – the supplied value should be stored unchanged.
        // --------------------------------------------------------------------
        Integer mergedB = map.merge("b", 3, Integer::sum);
        assertEquals(Integer.valueOf(3), mergedB);
        assertEquals(Integer.valueOf(3), map.get("b"));

        // --------------------------------------------------------------------
        // 3. Remapping function returns null – the entry must be removed.
        // --------------------------------------------------------------------
        Integer removed = map.merge("a", 0, (oldVal, newVal) -> null);
        assertNull(removed);
        assertFalse(map.containsKey("a"));

        // --------------------------------------------------------------------
        // 4. Null keys are supported (they are masked internally). Merge twice
        //    to verify that the value is accumulated correctly.
        // --------------------------------------------------------------------
        Integer nullKeyFirst = map.merge(null, 2, Integer::sum);
        assertEquals(Integer.valueOf(2), nullKeyFirst);
        Integer nullKeySecond = map.merge(null, 3, Integer::sum);
        assertEquals(Integer.valueOf(5), nullKeySecond);
        assertEquals(Integer.valueOf(5), map.get(null));

        // --------------------------------------------------------------------
        // 5. Passing a null remapping function must throw NPE (as required by the
        //    implementation contract).
        // --------------------------------------------------------------------
        try {
            map.merge("c", 1, null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
