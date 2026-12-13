package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#computeIfAbsent(Object, java.util.function.Function)}.
 */
public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_STest {

    @Test
    public void testComputeIfAbsent() {
        // Create a concrete instance of the abstract map using an anonymous subclass.
        // The abstract class requires a backing ConcurrentMap, so we supply a
        // ConcurrentHashMap instance.
        AbstractConcurrentNullSafeMap<Integer, String> map =
                new AbstractConcurrentNullSafeMap<Integer, String>(new ConcurrentHashMap<Integer, String>()) {};

        // --------------------------------------------------------------------
        // 1. Verify that the mapping function is invoked when the key is absent
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<Integer, String> mappingFunction = Mockito.mock(Function.class);
        Mockito.when(mappingFunction.apply(1)).thenReturn("one");

        // First call – key is absent, function should be invoked and result stored.
        String result1 = map.computeIfAbsent(1, mappingFunction);
        assertEquals("one", result1);
        // The function must have been called exactly once with the key 1.
        Mockito.verify(mappingFunction, Mockito.times(1)).apply(1);
        // The map now contains the computed value.
        assertEquals("one", map.get(1));

        // --------------------------------------------------------------------
        // 2. Verify that the mapping function is NOT invoked when the key is present
        // --------------------------------------------------------------------
        // Reset the mock to clear previous interactions.
        Mockito.reset(mappingFunction);
        // Second call – key already present, function should NOT be called.
        String result2 = map.computeIfAbsent(1, mappingFunction);
        assertEquals("one", result2);
        // No interaction with the mock after the reset.
        Mockito.verifyNoInteractions(mappingFunction);
        // The stored value remains unchanged.
        assertEquals("one", map.get(1));

        // --------------------------------------------------------------------
        // 3. Verify that a null key results in NullPointerException (null‑safety)
        // --------------------------------------------------------------------
        try {
            map.computeIfAbsent(null, k -> "nullValue");
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // --------------------------------------------------------------------
        // 4. Verify that a null mapping function results in NullPointerException
        // --------------------------------------------------------------------
        try {
            map.computeIfAbsent(2, null);
            fail("Expected NullPointerException for null mapping function");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // --------------------------------------------------------------------
        // 5. Verify that a mapping function returning null does NOT store a null value
        // --------------------------------------------------------------------
        Function<Integer, String> nullReturningFunction = k -> null;
        String result3 = map.computeIfAbsent(3, nullReturningFunction);
        assertNull(result3);
        // The map must still treat the key as absent (i.e., get returns null)
        assertNull(map.get(3));
    }
}
