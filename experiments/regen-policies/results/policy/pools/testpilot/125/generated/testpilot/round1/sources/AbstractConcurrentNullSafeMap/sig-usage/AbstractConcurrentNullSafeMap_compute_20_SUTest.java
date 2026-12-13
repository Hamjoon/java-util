package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

public class AbstractConcurrentNullSafeMap_compute_20_SUTest {

    @Test
    public void testCompute() {
        // Use the concrete null‑safe map implementation
        ConcurrentMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. Key present with a null value – compute should receive null and replace it
        map.put("a", null);
        Integer resultA = map.compute("a", (k, v) -> (v == null) ? 1 : v + 1);
        assertEquals(Integer.valueOf(1), resultA);
        assertEquals(Integer.valueOf(1), map.get("a"));

        // 2. Key absent – compute receives null as the current value
        Integer resultB = map.compute("b", (k, v) -> (v == null) ? 5 : v);
        assertEquals(Integer.valueOf(5), resultB);
        assertEquals(Integer.valueOf(5), map.get("b"));

        // 3. Returning null from the remapping function removes the entry
        Integer resultRemove = map.compute("a", (k, v) -> null);
        assertNull(resultRemove);
        assertFalse(map.containsKey("a"));

        // 4. Verify that the BiFunction is called with the correct arguments using Mockito
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mockFunc = (BiFunction<String, Integer, Integer>) Mockito.mock(BiFunction.class);
        Mockito.when(mockFunc.apply(Mockito.eq("c"), Mockito.isNull())).thenReturn(10);

        Integer resultC = map.compute("c", mockFunc);
        assertEquals(Integer.valueOf(10), resultC);
        assertEquals(Integer.valueOf(10), map.get("c"));
        Mockito.verify(mockFunc, Mockito.times(1)).apply("c", null);
    }
}
