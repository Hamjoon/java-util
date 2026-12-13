package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentHashMap;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_SBTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a concrete instance of the abstract map via an anonymous subclass,
        // providing a backing ConcurrentMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        // -------------------------------------------------
        // 1. Key absent – mapping function should be invoked and result stored
        // -------------------------------------------------
        String key1 = "key1";
        AtomicInteger calls1 = new AtomicInteger();
        Function<String, String> func1 = k -> {
            calls1.incrementAndGet();
            return "value1";
        };
        String result1 = map.computeIfAbsent(key1, func1);
        assertEquals("value1", result1);
        assertEquals(1, calls1.get());
        assertEquals("value1", map.get(key1));

        // -------------------------------------------------
        // 2. Key present with a non‑null value – mapping function must NOT be invoked
        // -------------------------------------------------
        Function<String, String> func2 = mock(Function.class);
        String result2 = map.computeIfAbsent(key1, func2);
        assertEquals("value1", result2);
        verify(func2, never()).apply(any());

        // -------------------------------------------------
        // 3. Key present with a null value (stored as sentinel) – mapping function should be invoked
        // -------------------------------------------------
        String key2 = "key2";
        map.put(key2, null); // internal map stores a sentinel for null
        AtomicInteger calls3 = new AtomicInteger();
        Function<String, String> func3 = k -> {
            calls3.incrementAndGet();
            return "value2";
        };
        String result3 = map.computeIfAbsent(key2, func3);
        assertEquals("value2", result3);
        assertEquals(1, calls3.get());
        assertEquals("value2", map.get(key2));

        // -------------------------------------------------
        // 4. Mapping function returns null – entry must be removed / not created
        // -------------------------------------------------
        String key3 = "key3";
        Function<String, String> func4 = k -> null;
        String result4 = map.computeIfAbsent(key3, func4);
        assertNull(result4);
        assertFalse(map.containsKey(key3));
    }
}
