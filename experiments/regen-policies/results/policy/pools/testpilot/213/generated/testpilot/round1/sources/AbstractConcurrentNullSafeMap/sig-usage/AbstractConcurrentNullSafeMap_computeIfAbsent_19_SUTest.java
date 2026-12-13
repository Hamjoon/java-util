package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Function;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#computeIfAbsent(Object, java.util.function.Function)}.
 */
public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_SUTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a concrete null‑safe concurrent map.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // -------------------------------------------------
        // 1. Key is absent – mapping function should be invoked
        //    exactly once and its result stored.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> absentFn = (Function<String, Integer>) Mockito.mock(Function.class);
        Mockito.when(absentFn.apply("absent")).thenReturn(42);

        Integer absentResult = map.computeIfAbsent("absent", absentFn);
        assertEquals(Integer.valueOf(42), absentResult);
        assertEquals(Integer.valueOf(42), map.get("absent"));
        Mockito.verify(absentFn, Mockito.times(1)).apply("absent");

        // -------------------------------------------------
        // 2. Key already present with a non‑null value – mapping
        //    function must NOT be invoked and the existing value
        //    must be returned.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> presentFn = (Function<String, Integer>) Mockito.mock(Function.class);
        map.put("present", 5);

        Integer presentResult = map.computeIfAbsent("present", presentFn);
        assertEquals(Integer.valueOf(5), presentResult);
        Mockito.verify(presentFn, Mockito.never()).apply(Mockito.any());

        // -------------------------------------------------
        // 3. Key present with a null value – null‑safe map treats
        //    this as “absent”, so the mapping function should be
        //    called and the null replaced.
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> nullFn = (Function<String, Integer>) Mockito.mock(Function.class);
        Mockito.when(nullFn.apply("nullKey")).thenReturn(7);
        map.put("nullKey", null);

        Integer nullResult = map.computeIfAbsent("nullKey", nullFn);
        assertEquals(Integer.valueOf(7), nullResult);
        assertEquals(Integer.valueOf(7), map.get("nullKey"));
        Mockito.verify(nullFn, Mockito.times(1)).apply("nullKey");
    }
}
