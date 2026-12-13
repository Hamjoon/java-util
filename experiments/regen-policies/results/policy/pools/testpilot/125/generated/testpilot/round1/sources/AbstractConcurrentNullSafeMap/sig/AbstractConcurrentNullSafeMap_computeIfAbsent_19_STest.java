package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_STest {

    @Test
    public void testComputeIfAbsent() {
        // -----------------------------------------------------------------
        // 1. When the key is absent the mapping function is invoked and the
        //    result is stored and returned.
        // -----------------------------------------------------------------
        ConcurrentNullSafeHashMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        Integer first = map.computeIfAbsent("key", k -> k.length());
        assertEquals(Integer.valueOf(1), first);
        assertEquals(Integer.valueOf(1), map.get("key"));

        // -----------------------------------------------------------------
        // 2. When the key is already present the mapping function must NOT be
        //    invoked and the existing value is returned.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> mockFunction = mock(Function.class);
        Integer second = map.computeIfAbsent("key", mockFunction);
        assertEquals(Integer.valueOf(1), second);
        verify(mockFunction, never()).apply(anyString());

        // -----------------------------------------------------------------
        // 3. Null keys are allowed – the mapping function receives the null
        //    key and the computed value is stored under the null key.
        // -----------------------------------------------------------------
        Integer nullKeyResult = map.computeIfAbsent(null, k -> 99);
        assertEquals(Integer.valueOf(99), nullKeyResult);
        assertEquals(Integer.valueOf(99), map.get(null));

        // -----------------------------------------------------------------
        // 4. If the mapping function returns null, no entry is added and null
        //    is returned, exactly as defined by Map.computeIfAbsent.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> nullReturning = mock(Function.class);
        when(nullReturning.apply("absent")).thenReturn(null);

        Integer nullResult = map.computeIfAbsent("absent", nullReturning);
        assertNull(nullResult);
        assertFalse(map.containsKey("absent"));
        verify(nullReturning, times(1)).apply("absent");
    }
}
