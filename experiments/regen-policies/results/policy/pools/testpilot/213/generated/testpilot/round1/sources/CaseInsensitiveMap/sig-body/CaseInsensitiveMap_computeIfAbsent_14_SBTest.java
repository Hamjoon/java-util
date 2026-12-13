package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfAbsent(Object, Function)}.
 */
public class CaseInsensitiveMap_computeIfAbsent_14_SBTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a case‑insensitive map whose values are the length of the key string.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // Counter to verify that the mapping function is invoked only once per absent key.
        AtomicInteger invocationCount = new AtomicInteger(0);
        // Capture the exact key that the mapping function receives.
        AtomicReference<String> receivedKey = new AtomicReference<>();

        Function<String, Integer> mappingFunction = key -> {
            invocationCount.incrementAndGet();
            receivedKey.set(key);
            // Return the length of the key (just a deterministic value).
            return key.length();
        };

        // First call – key is absent, mapping function should be executed.
        Integer first = map.computeIfAbsent("TeSt", mappingFunction);
        assertEquals(Integer.valueOf(4), first);
        assertEquals(1, invocationCount.get());
        assertEquals("TeSt", receivedKey.get());

        // Second call – same key but different case, value should already be present,
        // mapping function must NOT be executed again.
        Integer second = map.computeIfAbsent("test", mappingFunction);
        assertEquals(first, second);
        assertEquals(1, invocationCount.get()); // still only one invocation

        // Third call – a completely new key, mapping function should run again.
        Integer third = map.computeIfAbsent("AnotherKey", mappingFunction);
        assertEquals(Integer.valueOf(10), third);
        assertEquals(2, invocationCount.get());
        assertEquals("AnotherKey", receivedKey.get());

        // Verify that the map indeed contains the two distinct keys (case‑insensitively).
        assertTrue(map.containsKey("TEST"));
        assertTrue(map.containsKey("anotherkey"));
        assertEquals(2, map.size());
    }
}
