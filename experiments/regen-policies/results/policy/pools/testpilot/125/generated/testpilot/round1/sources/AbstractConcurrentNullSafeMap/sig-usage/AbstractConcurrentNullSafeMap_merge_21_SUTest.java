package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#merge(Object, Object, java.util.function.BiFunction)}.
 */
public class AbstractConcurrentNullSafeMap_merge_21_SUTest {

    @Test
    public void testMerge() {
        // Use the concrete null‑safe implementation provided in the library.
        ConcurrentMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. Key absent – merge should simply insert the supplied value.
        Integer absentResult = map.merge("a", 5, Integer::sum);
        assertEquals(Integer.valueOf(5), absentResult);
        assertEquals(Integer.valueOf(5), map.get("a"));

        // 2. Key present – remapping function must be invoked with (oldValue, newValue)
        //    and its result stored.
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockRemapper = Mockito.mock(BiFunction.class);
        Mockito.when(mockRemapper.apply(5, 3)).thenReturn(8);

        Integer presentResult = map.merge("a", 3, mockRemapper);
        assertEquals(Integer.valueOf(8), presentResult);
        assertEquals(Integer.valueOf(8), map.get("a"));
        Mockito.verify(mockRemapper).apply(5, 3);

        // 3. Remapping function returns null – entry must be removed.
        BiFunction<Integer, Integer, Integer> nullReturningRemapper = (oldV, newV) -> null;
        Integer removalResult = map.merge("a", 2, nullReturningRemapper);
        assertNull(removalResult);
        assertFalse(map.containsKey("a"));

        // 4. Merging a null value when the key already exists – the remapper receives the
        //    existing value and null, and its return value is stored.
        map.put("b", 10);
        Integer nullValueResult = map.merge("b", null, (oldV, newV) -> oldV);
        assertEquals(Integer.valueOf(10), nullValueResult);
        assertEquals(Integer.valueOf(10), map.get("b"));

        // 5. Merging a null value when the key is absent – the supplied null is stored
        //    (null‑safe map permits null values) and returned.
        Integer nullAbsentResult = map.merge("c", null, (oldV, newV) -> 1);
        assertNull(nullAbsentResult);
        assertTrue(map.containsKey("c"));
        assertNull(map.get("c"));
    }
}
