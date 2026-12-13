package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_SBTest {

    /**
     * Tests the contract of {@code computeIfAbsent}:
     * <ul>
     *   <li>When the key is absent the mapping function is invoked and its result is stored.</li>
     *   <li>When the key already has a non‑null value the mapping function is NOT invoked.</li>
     *   <li>When the key is present but mapped to {@code null} (handled internally by a sentinel) the
     *       mapping function is invoked.</li>
     *   <li>If the mapping function returns {@code null} the entry is removed and {@code null}
     *       is returned.</li>
     * </ul>
     */
    @Test
    public void testComputeIfAbsent() {
        // --------------------------------------------------------------------
        // Create a concrete instance of the abstract class.
        // The abstract class already provides all required behaviour, so an
        // anonymous subclass is sufficient.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            // The abstract class already supplies a default constructor that
            // creates an internal ConcurrentHashMap, so no additional code is needed.
        };

        // --------------------------------------------------------------------
        // 1. Key absent – mapping function should be called and value stored.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, String> firstFn = (Function<String, String>) Mockito.mock(Function.class);
        Mockito.when(firstFn.apply("absent")).thenReturn("computed");

        assertNull("Map should not contain the key before computeIfAbsent", map.get("absent"));
        String firstResult = map.computeIfAbsent("absent", firstFn);
        assertEquals("computed", firstResult);
        assertEquals("computed", map.get("absent"));
        Mockito.verify(firstFn, Mockito.times(1)).apply("absent");

        // --------------------------------------------------------------------
        // 2. Key present with a non‑null value – mapping function must NOT be called.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, String> secondFn = (Function<String, String>) Mockito.mock(Function.class);
        Mockito.when(secondFn.apply(Mockito.anyString())).thenReturn("newValue");

        String secondResult = map.computeIfAbsent("absent", secondFn);
        assertEquals("computed", secondResult);               // original value returned
        assertEquals("computed", map.get("absent"));          // map unchanged
        Mockito.verifyZeroInteractions(secondFn);             // mapping function never invoked

        // --------------------------------------------------------------------
        // 3. Key present but mapped to null (handled by NullSentinel) – mapping function should be called.
        // --------------------------------------------------------------------
        map.put("nullKey", null); // stores a NullSentinel internally
        @SuppressWarnings("unchecked")
        Function<String, String> thirdFn = (Function<String, String>) Mockito.mock(Function.class);
        Mockito.when(thirdFn.apply("nullKey")).thenReturn("replaced");

        String thirdResult = map.computeIfAbsent("nullKey", thirdFn);
        assertEquals("replaced", thirdResult);
        assertEquals("replaced", map.get("nullKey"));
        Mockito.verify(thirdFn, Mockito.times(1)).apply("nullKey");

        // --------------------------------------------------------------------
        // 4. Mapping function returns null – entry must be removed and null returned.
        // --------------------------------------------------------------------
        Function<String, String> nullReturningFn = k -> null; // simple lambda, no need for a mock

        String fourthResult = map.computeIfAbsent("toBeRemoved", nullReturningFn);
        assertNull("Result should be null when mapping function returns null", fourthResult);
        assertNull("Map must not contain the key after a null result", map.get("toBeRemoved"));
    }
}
