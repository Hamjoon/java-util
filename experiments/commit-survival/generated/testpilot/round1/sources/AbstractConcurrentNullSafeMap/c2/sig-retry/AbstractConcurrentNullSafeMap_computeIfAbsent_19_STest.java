package com.cedarsoftware.util;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_STest {

    @Test
    public void testComputeIfAbsent() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The abstract class requires a backing ConcurrentMap to be supplied via its constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {
                };

        // Mock a mapping function so we can verify how many times it is invoked.
        @SuppressWarnings("unchecked")
        Function<String, Integer> mappingFunction = (Function<String, Integer>) Mockito.mock(Function.class);
        Mockito.when(mappingFunction.apply("key")).thenReturn(42);

        // 1️⃣ First call – key is absent, function should be invoked and result stored.
        Integer first = map.computeIfAbsent("key", mappingFunction);
        assertEquals(Integer.valueOf(42), first);
        Mockito.verify(mappingFunction, Mockito.times(1)).apply("key");

        // 2️⃣ Second call – key is already present, function must NOT be invoked again.
        Integer second = map.computeIfAbsent("key", mappingFunction);
        assertEquals(Integer.valueOf(42), second);
        // Still only one invocation total.
        Mockito.verify(mappingFunction, Mockito.times(1)).apply("key");

        // 3️⃣ Null key – the map is null‑safe and should reject a null key.
        try {
            map.computeIfAbsent(null, k -> 99);
            fail("Expected NullPointerException or IllegalArgumentException for null key");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected exception – test passes.
        }
    }
}
