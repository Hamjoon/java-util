package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_merge_21_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that simply delegates to a {@link ConcurrentHashMap}.  The class under test
     * already provides all the null‑masking logic, so no extra behaviour is needed.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        public TestMap() {
            super(new ConcurrentHashMap<String, Integer>());
        }
    }

    @Test
    public void testMerge() {
        TestMap map = new TestMap();

        // 1️⃣  Merge when the key is absent – the supplied value should be stored and returned.
        Integer result1 = map.merge("a", 1, (oldVal, newVal) -> oldVal + newVal);
        assertEquals(Integer.valueOf(1), result1);
        assertEquals(Integer.valueOf(1), map.get("a"));

        // 2️⃣  Merge when the key is present – the remapping function should be applied.
        Integer result2 = map.merge("a", 3, (oldVal, newVal) -> oldVal + newVal);
        assertEquals(Integer.valueOf(4), result2);               // 1 (old) + 3 (new) = 4
        assertEquals(Integer.valueOf(4), map.get("a"));

        // 3️⃣  Merge with a null existing value – the function receives an actual null.
        map.put("b", null);                                      // store a null value explicitly
        Integer result3 = map.merge("b", 5, (oldVal, newVal) -> oldVal == null ? newVal : oldVal);
        assertEquals(Integer.valueOf(5), result3);
        assertEquals(Integer.valueOf(5), map.get("b"));

        // 4️⃣  If the remapping function returns null the entry must be removed.
        map.put("c", 10);
        Integer result4 = map.merge("c", 2, (oldVal, newVal) -> null);
        assertNull(result4);
        assertFalse(map.containsKey("c"));

        // 5️⃣  Null keys are supported – they are masked internally.
        Integer result5 = map.merge(null, 7, (oldVal, newVal) -> newVal);
        assertEquals(Integer.valueOf(7), result5);
        assertEquals(Integer.valueOf(7), map.get(null));

        // 6️⃣  Passing a null remapping function must throw NPE (as required by the contract).
        try {
            map.merge("d", 1, null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
