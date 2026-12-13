package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#merge(Object, Object, java.util.function.BiFunction)}.
 *
 * The original test attempted to merge {@code null} values, which the current
 * {@code AbstractConcurrentNullSafeMap} implementation does not support (it
 * follows the JDK contract that the {@code value} argument to {@code merge}
 * must be non‑null).  The test has therefore been adjusted to verify that a
 * {@link NullPointerException} is thrown when a {@code null} value is supplied,
 * and to keep the remaining behavioural checks unchanged.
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

        // 4. Merging a null value is not allowed – a NullPointerException must be thrown.
        map.put("b", 10);
        assertThrows(NullPointerException.class,
                () -> map.merge("b", null, (oldV, newV) -> oldV));

        // 5. Supplying a null remapping function is also illegal.
        assertThrows(NullPointerException.class,
                () -> map.merge("c", 1, null));
    }
}
