package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_compute_20_SBUTest {

    @Test
    public void testCompute() {
        // Use an anonymous concrete subclass of the abstract class.
        // The constructor of AbstractConcurrentNullSafeMap expects a raw
        // ConcurrentMap, so we cast the generic ConcurrentHashMap accordingly.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>((ConcurrentMap) new ConcurrentHashMap<String, Integer>()) { };

        // ------------------------------------------------------------
        // 1. compute on a missing key – function returns a non‑null value.
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> addFunc = mock(BiFunction.class);
        when(addFunc.apply(eq("missingKey"), isNull())).thenReturn(10);

        Integer r1 = map.compute("missingKey", addFunc);
        assertEquals(Integer.valueOf(10), r1);
        assertEquals(Integer.valueOf(10), map.get("missingKey"));
        verify(addFunc, times(1)).apply("missingKey", null);

        // ------------------------------------------------------------
        // 2. compute on an existing key whose current value is null.
        // ------------------------------------------------------------
        map.put("nullValueKey", null);
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> replaceNullFunc = mock(BiFunction.class);
        when(replaceNullFunc.apply(eq("nullValueKey"), isNull())).thenReturn(20);

        Integer r2 = map.compute("nullValueKey", replaceNullFunc);
        assertEquals(Integer.valueOf(20), r2);
        assertEquals(Integer.valueOf(20), map.get("nullValueKey"));
        verify(replaceNullFunc, times(1)).apply("nullValueKey", null);

        // ------------------------------------------------------------
        // 3. compute on a present key with a non‑null value – update it.
        // ------------------------------------------------------------
        map.put("presentKey", 5);
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> incFunc = mock(BiFunction.class);
        when(incFunc.apply(eq("presentKey"), eq(5))).thenReturn(6);

        Integer r3 = map.compute("presentKey", incFunc);
        assertEquals(Integer.valueOf(6), r3);
        assertEquals(Integer.valueOf(6), map.get("presentKey"));
        verify(incFunc, times(1)).apply("presentKey", 5);

        // ------------------------------------------------------------
        // 4. compute where the remapping function returns null – entry removed.
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> removeFunc = mock(BiFunction.class);
        when(removeFunc.apply(eq("toBeRemoved"), isNull())).thenReturn(null);

        Integer r4 = map.compute("toBeRemoved", removeFunc);
        assertNull(r4);
        assertFalse(map.containsKey("toBeRemoved"));
        verify(removeFunc, times(1)).apply("toBeRemoved", null);
    }
}
