package com.cedarsoftware.util;

// Use the concrete implementation that extends AbstractConcurrentNullSafeMap
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.function.BiFunction;

public class AbstractConcurrentNullSafeMap_merge_21_STest {

    @Test
    public void testMerge() {
        // Create a concrete map instance (ConcurrentNullSafeHashMap extends AbstractConcurrentNullSafeMap)
        ConcurrentNullSafeHashMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // 1) Merge when the key is absent – the supplied value should be stored and returned.
        Integer resultAbsent = map.merge("absentKey", 5, (oldVal, newVal) -> oldVal + newVal);
        assertEquals("When key is absent, merge should return the supplied value", Integer.valueOf(5), resultAbsent);
        assertTrue("Map should now contain the new entry", map.containsKey("absentKey"));
        assertEquals(Integer.valueOf(5), map.get("absentKey"));

        // 2) Merge when the key is present – the remapping function should be applied.
        map.put("presentKey", 10);
        BiFunction<? super Integer, ? super Integer, ? extends Integer> sumFunction = (oldVal, newVal) -> oldVal + newVal;
        Integer resultPresent = map.merge("presentKey", 7, sumFunction);
        assertEquals("When key is present, merge should apply the remapping function", Integer.valueOf(17), resultPresent);
        assertEquals("Map should contain the result of the remapping function", Integer.valueOf(17), map.get("presentKey"));

        // 3) Ensure the remapping function is NOT invoked when the key is absent.
        // We'll use a BiFunction that throws if called.
        BiFunction<Integer, Integer, Integer> explodingFunction = (oldVal, newVal) -> {
            throw new AssertionError("Remapping function should not be called for absent keys");
        };
        Integer resultAbsent2 = map.merge("anotherAbsent", 42, explodingFunction);
        assertEquals("Merge with absent key should return the supplied value even with a dangerous function",
                Integer.valueOf(42), resultAbsent2);
        assertEquals(Integer.valueOf(42), map.get("anotherAbsent"));

        // 4) Merge when the existing value is null (null‑safe behavior).
        map.put("nullKey", null);
        BiFunction<Integer, Integer, Integer> nullAwareFunction = (oldVal, newVal) -> (oldVal == null) ? newVal : oldVal + newVal;
        Integer resultNull = map.merge("nullKey", 8, nullAwareFunction);
        assertEquals("When existing value is null, remapping function should receive null as first argument",
                Integer.valueOf(8), resultNull);
        assertEquals(Integer.valueOf(8), map.get("nullKey"));
    }
}
