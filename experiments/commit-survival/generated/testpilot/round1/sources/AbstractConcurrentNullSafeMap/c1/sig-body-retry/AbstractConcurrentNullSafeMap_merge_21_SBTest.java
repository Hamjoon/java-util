package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#merge(Object, Object, BiFunction)}.
 */
public class AbstractConcurrentNullSafeMap_merge_21_SBTest {

    @Test
    @SuppressWarnings("unchecked") // suppress unchecked cast warnings for the test harness
    public void testMerge() {
        // Create a concrete instance of the abstract class using an underlying ConcurrentHashMap.
        // The constructor of AbstractConcurrentNullSafeMap expects a raw ConcurrentMap, so we
        // instantiate it with a raw ConcurrentHashMap and cast it to the generic type we need.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap(
                new ConcurrentHashMap()) {
        };

        // 1. Merge when the key is absent – the supplied value should be stored and returned.
        Integer r1 = map.merge("key1", 1, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(1), r1);
        assertEquals(Integer.valueOf(1), map.get("key1"));

        // 2. Merge when the key is present – the remapping function should be invoked.
        Integer r2 = map.merge("key1", 2, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(3), r2);
        assertEquals(Integer.valueOf(3), map.get("key1"));

        // 3. If the remapping function returns null the entry must be removed.
        Integer r3 = map.merge("key1", 5, (oldV, newV) -> null);
        assertNull(r3);
        assertFalse(map.containsKey("key1"));

        // 4. Null keys are supported (they are masked internally). Merge should behave like a normal put.
        Integer r4 = map.merge(null, 10, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(10), r4);
        assertEquals(Integer.valueOf(10), map.get(null));

        // 5. A null remapping function must cause a NullPointerException.
        try {
            map.merge("key2", 1, null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
