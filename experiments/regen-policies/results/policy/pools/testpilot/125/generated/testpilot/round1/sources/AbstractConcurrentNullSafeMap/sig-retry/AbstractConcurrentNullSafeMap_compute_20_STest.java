package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#compute(Object, BiFunction)}.
 */
public class AbstractConcurrentNullSafeMap_compute_20_STest {

    @Test
    public void testCompute() {
        // Create a concrete instance of the abstract map (no extra behaviour needed for the test)
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        // 1. Existing key – function receives current value and result is stored
        map.put("a", 1);
        Integer r1 = map.compute("a", new BiFunction<String, Integer, Integer>() {
            @Override
            public Integer apply(String k, Integer v) {
                assertEquals("a", k);
                assertEquals(Integer.valueOf(1), v);
                return v + 1;               // increment
            }
        });
        assertEquals(Integer.valueOf(2), r1);
        assertEquals(Integer.valueOf(2), map.get("a"));

        // 2. Absent key – function receives null as the current value and result is stored
        Integer r2 = map.compute("b", new BiFunction<String, Integer, Integer>() {
            @Override
            public Integer apply(String k, Integer v) {
                assertEquals("b", k);
                assertNull(v);
                return 10;                  // new entry
            }
        });
        assertEquals(Integer.valueOf(10), r2);
        assertEquals(Integer.valueOf(10), map.get("b"));
        assertTrue(map.containsKey("b"));

        // 3. Function returns null – entry must be removed
        Integer r3 = map.compute("a", new BiFunction<String, Integer, Integer>() {
            @Override
            public Integer apply(String k, Integer v) {
                assertEquals("a", k);
                assertEquals(Integer.valueOf(2), v);
                return null;                // signal removal
            }
        });
        assertNull(r3);
        assertFalse(map.containsKey("a"));

        // Final sanity checks
        assertEquals(1, map.size());          // only key "b" should remain
        assertTrue(map.containsKey("b"));
        assertEquals(Integer.valueOf(10), map.get("b"));
    }
}
