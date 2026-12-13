package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_SUTest {

    @Test
    public void testComputeIfAbsent() {
        // Concrete implementation of the abstract map that supports null values
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentHashMapNullSafe<>();

        // 1. Key absent – mapping function should be invoked and result stored
        @SuppressWarnings("unchecked")
        Function<String, Integer> fnAbsent = mock(Function.class);
        when(fnAbsent.apply("absent")).thenReturn(10);

        Integer result1 = map.computeIfAbsent("absent", fnAbsent);
        assertEquals(Integer.valueOf(10), result1);
        assertEquals(Integer.valueOf(10), map.get("absent"));
        verify(fnAbsent, times(1)).apply("absent");

        // 2. Key present with a null value – mapping function should be invoked (null is treated as absent)
        map.put("nullKey", null);
        @SuppressWarnings("unchecked")
        Function<String, Integer> fnNull = mock(Function.class);
        when(fnNull.apply("nullKey")).thenReturn(20);

        Integer result2 = map.computeIfAbsent("nullKey", fnNull);
        assertEquals(Integer.valueOf(20), result2);
        assertEquals(Integer.valueOf(20), map.get("nullKey"));
        verify(fnNull, times(1)).apply("nullKey");

        // 3. Key present with a non‑null value – mapping function must NOT be invoked
        map.put("present", 30);
        @SuppressWarnings("unchecked")
        Function<String, Integer> fnPresent = mock(Function.class);
        // even if we stub it, it should never be called
        when(fnPresent.apply("present")).thenReturn(40);

        Integer result3 = map.computeIfAbsent("present", fnPresent);
        assertEquals(Integer.valueOf(30), result3);
        assertEquals(Integer.valueOf(30), map.get("present"));
        verify(fnPresent, never()).apply(anyString());
    }
}
