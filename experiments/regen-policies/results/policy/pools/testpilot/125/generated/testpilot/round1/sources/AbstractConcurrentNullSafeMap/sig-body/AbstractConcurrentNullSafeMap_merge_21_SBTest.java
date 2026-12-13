package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

public class AbstractConcurrentNullSafeMap_merge_21_SBTest {

    @Test
    public void testMerge() {
        // Create a minimal concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            private final ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();

            @Override
            protected ConcurrentMap<Object, Object> internalMap() {
                return internal;
            }

            @Override
            protected Object maskNullKey(Object key) {
                return key; // no special masking
            }

            @Override
            protected Object maskNullValue(Object value) {
                return value; // no special masking
            }

            @Override
            protected Object unmaskNullKey(Object key) {
                return key;
            }

            @Override
            protected Object unmaskNullValue(Object value) {
                return value;
            }
        };

        // 1. Merge when key is absent – should behave like put and return the supplied value.
        Integer r1 = map.merge("a", 1, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(1), r1);
        assertEquals(Integer.valueOf(1), map.get("a"));

        // 2. Merge when key is present – remapping function should be applied.
        Integer r2 = map.merge("a", 2, (oldV, newV) -> oldV + newV);
        assertEquals(Integer.valueOf(3), r2);
        assertEquals(Integer.valueOf(3), map.get("a"));

        // 3. Remapping function returns null – entry must be removed and null returned.
        Integer r3 = map.merge("a", 5, (oldV, newV) -> null);
        assertNull(r3);
        assertFalse(map.containsKey("a"));
        assertNull(map.get("a"));

        // 4. Null remapping function should throw NPE.
        try {
            map.merge("b", 1, null);
            fail("Expected NullPointerException for null remappingFunction");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. Null value argument should also throw NPE (as per implementation).
        try {
            map.merge("c", null, (oldV, newV) -> oldV);
            fail("Expected NullPointerException for null value");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
