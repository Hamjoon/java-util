package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Fixed test for {@link AbstractConcurrentNullSafeMap#merge(Object, Object, java.util.function.BiFunction)}.
 * The abstract class requires a {@code ConcurrentMap} to be supplied to its constructor and
 * the mask/unmask methods must use the generic key/value types, not {@code Object}.
 */
public class AbstractConcurrentNullSafeMap_merge_21_SBTest {

    @Test
    public void testMerge() {
        // Minimal concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {

                    @Override
                    protected String maskNullKey(String key) {
                        // No special handling – just return the key.
                        return key;
                    }

                    @Override
                    protected Integer maskNullValue(Integer value) {
                        // No special handling – just return the value.
                        return value;
                    }

                    @Override
                    protected String unmaskNullKey(String key) {
                        // No special handling – just return the key.
                        return key;
                    }

                    @Override
                    protected Integer unmaskNullValue(Integer value) {
                        // No special handling – just return the value.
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

        // 5. Null value argument should also throw NPE (as per ConcurrentMap contract).
        try {
            map.merge("c", null, (oldV, newV) -> oldV);
            fail("Expected NullPointerException for null value");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
