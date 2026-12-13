package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeMap;   // corrected import
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.BiFunction;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_compute_20_SBTest {

    @Test
    public void testCompute() {
        // Use the concrete implementation provided by the library.
        ConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeMap<>();

        // 1. compute on an existing key – should replace the value.
        map.put("a", 1);
        Integer incResult = map.compute("a", (k, v) -> v + 1);
        assertEquals(Integer.valueOf(2), incResult);
        assertEquals(Integer.valueOf(2), map.get("a"));

        // 2. compute on a missing key – the remapping function receives null as the old value.
        Integer absentResult = map.compute("b", (k, v) -> v == null ? 10 : v);
        assertEquals(Integer.valueOf(10), absentResult);
        assertEquals(Integer.valueOf(10), map.get("b"));

        // 3. compute with a null key – the map must mask the null key internally.
        Integer nullKeyResult = map.compute(null, (k, v) -> v == null ? 20 : v);
        assertEquals(Integer.valueOf(20), nullKeyResult);
        assertEquals(Integer.valueOf(20), map.get(null));

        // 4. compute that returns null – the entry must be removed.
        Integer removedResult = map.compute("a", (k, v) -> null);
        assertNull(removedResult);
        assertFalse(map.containsKey("a"));

        // 5. verify that the remapping function receives *unmasked* key and value.
        @SuppressWarnings("unchecked")
        BiFunction<String, Integer, Integer> mockFn = (BiFunction<String, Integer, Integer>) Mockito.mock(BiFunction.class);
        Mockito.when(mockFn.apply(Mockito.eq("c"), Mockito.isNull())).thenReturn(30);
        map.compute("c", mockFn);
        Mockito.verify(mockFn).apply("c", null);
        assertEquals(Integer.valueOf(30), map.get("c"));
    }
}
