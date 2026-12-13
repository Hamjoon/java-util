package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#merge(Object, Object, BiFunction)}.
 */
public class AbstractConcurrentNullSafeMap_merge_21_STest {

    /** Simple concrete implementation of the abstract class for testing. */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        @Override
        protected ConcurrentMap<String, Integer> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testMerge() {
        TestMap map = new TestMap();

        // 1. Key absent – value should be inserted and remapping function must NOT be called.
        Integer absentResult = map.merge("absent", 1, (oldV, newV) -> {
            fail("Remapping function should not be invoked for absent key");
            return oldV;
        });
        assertEquals(Integer.valueOf(1), absentResult);
        assertEquals(Integer.valueOf(1), map.get("absent"));

        // 2. Key present – remapping function is applied, result stored and returned.
        map.put("present", 2);
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockFunction = (BiFunction<Integer, Integer, Integer>) Mockito.mock(BiFunction.class);
        Mockito.when(mockFunction.apply(2, 3)).thenReturn(5);

        Integer presentResult = map.merge("present", 3, mockFunction);
        assertEquals(Integer.valueOf(5), presentResult);
        assertEquals(Integer.valueOf(5), map.get("present"));
        Mockito.verify(mockFunction).apply(2, 3);

        // 3. Remapping function returns null – entry must be removed and null returned.
        map.put("remove", 4);
        Integer removeResult = map.merge("remove", 5, (oldV, newV) -> null);
        assertNull(removeResult);
        assertFalse(map.containsKey("remove"));
    }
}
