package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_merge_21_STest {

    @Test
    public void testMerge() {
        // Create a concrete instance of the abstract class using a backing ConcurrentHashMap
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        // 1. Key absent – merge should store the supplied value and return it
        Integer r1 = map.merge("key1", 10, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(10), r1);
        assertEquals(Integer.valueOf(10), map.get("key1"));

        // 2. Key present – remapping function should be applied and result stored
        Integer r2 = map.merge("key1", 5, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(15), r2);
        assertEquals(Integer.valueOf(15), map.get("key1"));

        // 3. Remapping function returns null – entry must be removed
        Integer r3 = map.merge("key1", 99, (oldV, newV) -> null);
        assertNull(r3);
        assertFalse(map.containsKey("key1"));

        // 4. Null key – should throw NullPointerException (null‑safe map does not allow null keys)
        try {
            map.merge(null, 1, (oldV, newV) -> oldV);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException ignored) {
        }

        // 5. Null value argument – should also throw NullPointerException per Map.merge contract
        try {
            map.merge("key2", null, (oldV, newV) -> oldV);
            fail("Expected NullPointerException for null value");
        } catch (NullPointerException ignored) {
        }
    }
}
