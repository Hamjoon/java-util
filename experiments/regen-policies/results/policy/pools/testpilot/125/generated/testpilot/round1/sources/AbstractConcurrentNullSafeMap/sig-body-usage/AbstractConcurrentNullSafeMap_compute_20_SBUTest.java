package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_compute_20_SBUTest {

    /**
     * Verifies the contract of {@code AbstractConcurrentNullSafeMap#compute(Object,BiFunction)}:
     * <ul>
     *   <li>computes a value for a missing key</li>
     *   <li>computes a value when the existing value is {@code null}</li>
     *   <li>removes the mapping when the remapping function returns {@code null}</li>
     *   <li>accepts a {@code null} key (the map is null‑safe)</li>
     *   <li>returns the value produced by the remapping function (or {@code null})</li>
     * </ul>
     */
    @Test
    public void testCompute() {
        // -----------------------------------------------------------------
        // 1. Set‑up a concrete instance of the abstract class.
        // -----------------------------------------------------------------
        class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
            TestMap() {
                super(new ConcurrentHashMap<>());
            }
        }
        TestMap map = new TestMap();

        // -----------------------------------------------------------------
        // 2. Compute on a completely absent key – the function should be
        //    invoked with a null old value and the result stored.
        // -----------------------------------------------------------------
        Integer result1 = map.compute("absent", (k, v) -> (v == null) ? 42 : v + 1);
        assertEquals(Integer.valueOf(42), result1);
        assertEquals(Integer.valueOf(42), map.get("absent"));

        // -----------------------------------------------------------------
        // 3. Compute on a key that already has a non‑null value.
        // -----------------------------------------------------------------
        map.put("present", 5);
        Integer result2 = map.compute("present", (k, v) -> v + 10);
        assertEquals(Integer.valueOf(15), result2);
        assertEquals(Integer.valueOf(15), map.get("present"));

        // -----------------------------------------------------------------
        // 4. Compute on a key whose current value is null.
        // -----------------------------------------------------------------
        map.put("nullValue", null);
        Integer result3 = map.compute("nullValue", (k, v) -> (v == null) ? 1 : v + 1);
        assertEquals(Integer.valueOf(1), result3);
        assertEquals(Integer.valueOf(1), map.get("nullValue"));

        // -----------------------------------------------------------------
        // 5. Compute that returns null – the entry must be removed.
        // -----------------------------------------------------------------
        map.put("toRemove", 99);
        Integer result4 = map.compute("toRemove", (k, v) -> null);
        assertNull(result4);
        assertNull(map.get("toRemove"));
        assertFalse(map.containsKey("toRemove"));

        // -----------------------------------------------------------------
        // 6. Compute with a null key – the map must treat it like any other key.
        // -----------------------------------------------------------------
        map.put(null, 7);
        Integer result5 = map.compute(null, (k, v) -> v + 3);
        assertEquals(Integer.valueOf(10), result5);
        assertEquals(Integer.valueOf(10), map.get(null));

        // -----------------------------------------------------------------
        // 7. Compute with a null key where the remapping function returns null –
        //    the mapping should disappear.
        // -----------------------------------------------------------------
        Integer result6 = map.compute(null, (k, v) -> null);
        assertNull(result6);
        assertNull(map.get(null));
        assertFalse(map.containsKey(null));
    }
}
