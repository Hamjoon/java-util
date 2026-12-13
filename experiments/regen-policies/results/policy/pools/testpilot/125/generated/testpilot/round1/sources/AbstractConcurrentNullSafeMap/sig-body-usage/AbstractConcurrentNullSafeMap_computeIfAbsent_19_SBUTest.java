package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Function;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_SBUTest {

    @Test
    public void testComputeIfAbsent() {
        // Use the concrete implementation that extends AbstractConcurrentNullSafeMap
        ConcurrentHashMapNullSafe<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // -----------------------------------------------------------------
        // 1. Absent key – mapping function should be invoked and result stored
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> mapper1 = (Function<String, Integer>) mock(Function.class);
        when(mapper1.apply("key1")).thenReturn(10);

        Integer result1 = map.computeIfAbsent("key1", mapper1);
        assertEquals(Integer.valueOf(10), result1);
        // mapping function must have been called exactly once
        verify(mapper1, times(1)).apply("key1");
        // value must now be present in the map
        assertEquals(Integer.valueOf(10), map.get("key1"));

        // -----------------------------------------------------------------
        // 2. Existing non‑null key – mapping function must NOT be invoked again
        // -----------------------------------------------------------------
        reset(mapper1); // clear previous interactions
        Integer result2 = map.computeIfAbsent("key1", mapper1);
        assertEquals(Integer.valueOf(10), result2);
        // mapping function should never be called this time
        verifyNoInteractions(mapper1);
        // map still contains the original value
        assertEquals(Integer.valueOf(10), map.get("key1"));

        // -----------------------------------------------------------------
        // 3. Key present with a null value (stored via sentinel) – should compute
        // -----------------------------------------------------------------
        map.put("key2", null); // stores a NullSentinel internally
        @SuppressWarnings("unchecked")
        Function<String, Integer> mapper2 = (Function<String, Integer>) mock(Function.class);
        when(mapper2.apply("key2")).thenReturn(20);

        Integer result3 = map.computeIfAbsent("key2", mapper2);
        assertEquals(Integer.valueOf(20), result3);
        verify(mapper2, times(1)).apply("key2");
        // new non‑null value must replace the sentinel
        assertEquals(Integer.valueOf(20), map.get("key2"));

        // -----------------------------------------------------------------
        // 4. Mapping function returns null – key must be removed and null returned
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> mapper3 = (Function<String, Integer>) mock(Function.class);
        when(mapper3.apply("key3")).thenReturn(null);

        // key3 is absent initially
        Integer result4 = map.computeIfAbsent("key3", mapper3);
        assertNull(result4);
        verify(mapper3, times(1)).apply("key3");
        // after a null result the map must not contain the key
        assertFalse(map.containsKey("key3"));
        assertNull(map.get("key3"));

        // -----------------------------------------------------------------
        // 5. Ensure that a subsequent computeIfAbsent after a null result
        //    recomputes the value (mapper called again)
        // -----------------------------------------------------------------
        reset(mapper3);
        when(mapper3.apply("key3")).thenReturn(30);
        Integer result5 = map.computeIfAbsent("key3", mapper3);
        assertEquals(Integer.valueOf(30), result5);
        verify(mapper3, times(1)).apply("key3");
        assertEquals(Integer.valueOf(30), map.get("key3"));
    }
}
