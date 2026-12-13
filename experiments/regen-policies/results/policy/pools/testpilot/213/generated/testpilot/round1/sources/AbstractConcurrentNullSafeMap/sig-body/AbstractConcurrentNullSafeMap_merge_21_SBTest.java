package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public class AbstractConcurrentNullSafeMap_merge_21_SBTest {

    @Test
    public void testMerge() {
        // Create a concrete instance of the abstract class using a plain ConcurrentHashMap as the backing store
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        // 1) Merge when the key is absent – the supplied value should be stored and returned
        Integer result = map.merge("absent", 10, (oldVal, newVal) -> oldVal + newVal);
        assertEquals(Integer.valueOf(10), result);
        assertTrue(map.containsKey("absent"));
        assertEquals(Integer.valueOf(10), map.get("absent"));

        // 2) Merge when the key is present – the remapping function should be applied
        map.put("present", 1);
        result = map.merge("present", 2, (oldVal, newVal) -> oldVal + newVal);
        assertEquals(Integer.valueOf(3), result);
        assertEquals(Integer.valueOf(3), map.get("present"));

        // 3) Remapping function returns null – the entry must be removed and null returned
        result = map.merge("present", 5, (oldVal, newVal) -> null);
        assertNull(result);
        assertFalse(map.containsKey("present"));

        // 4) Null remapping function should throw NPE
        try {
            map.merge("any", 1, null);
            fail("Expected NullPointerException for null remappingFunction");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5) Null value argument should throw NPE (as the implementation requires non‑null value)
        try {
            map.merge("any", null, (oldVal, newVal) -> oldVal);
            fail("Expected NullPointerException for null value argument");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
