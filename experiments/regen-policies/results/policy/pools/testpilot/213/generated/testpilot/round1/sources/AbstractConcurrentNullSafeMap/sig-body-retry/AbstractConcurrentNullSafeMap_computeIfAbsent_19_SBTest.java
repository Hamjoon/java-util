package com.cedarsoftware.util;

import com.cedarsoftware.util.concurrent.ConcurrentNullSafeHashMap;   // correct location of the concrete map
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#computeIfAbsent(Object, java.util.function.Function)}.
 */
public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_SBTest {

    @Test
    public void testComputeIfAbsent() {
        // -----------------------------------------------------------------
        // 1. Normal absent‑key case – mapping function is invoked and result stored
        // -----------------------------------------------------------------
        ConcurrentNullSafeHashMap<String, String> map = new ConcurrentNullSafeHashMap<>();

        @SuppressWarnings("unchecked")
        Function<String, String> firstFn = (Function<String, String>) Mockito.mock(Function.class);
        Mockito.when(firstFn.apply("key1")).thenReturn("value1");

        String r1 = map.computeIfAbsent("key1", firstFn);
        assertEquals("value1", r1);
        assertEquals("value1", map.get("key1"));
        Mockito.verify(firstFn, Mockito.times(1)).apply("key1");

        // -----------------------------------------------------------------
        // 2. Key already present with non‑null value – mapping function must NOT be called
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, String> secondFn = (Function<String, String>) Mockito.mock(Function.class);
        // even if we stub it, it should never be invoked
        Mockito.when(secondFn.apply(Mockito.anyString())).thenReturn("shouldNotBeUsed");

        String r2 = map.computeIfAbsent("key1", secondFn);
        assertEquals("value1", r2);               // same value as before
        assertEquals("value1", map.get("key1"));   // map unchanged
        Mockito.verifyNoInteractions(secondFn);

        // -----------------------------------------------------------------
        // 3. Key present but mapped to null – mapping function is invoked
        // -----------------------------------------------------------------
        map.put("nullKey", null); // stores a NullSentinel internally
        assertNull(map.get("nullKey")); // public view is null

        @SuppressWarnings("unchecked")
        Function<String, String> thirdFn = (Function<String, String>) Mockito.mock(Function.class);
        Mockito.when(thirdFn.apply("nullKey")).thenReturn("replaced");

        String r3 = map.computeIfAbsent("nullKey", thirdFn);
        assertEquals("replaced", r3);
        assertEquals("replaced", map.get("nullKey"));
        Mockito.verify(thirdFn, Mockito.times(1)).apply("nullKey");

        // -----------------------------------------------------------------
        // 4. Mapping function returns null – entry must be removed (or stay absent)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, String> nullReturningFn = (Function<String, String>) Mockito.mock(Function.class);
        Mockito.when(nullReturningFn.apply("toBeRemoved")).thenReturn(null);

        // key does not exist yet
        String r4 = map.computeIfAbsent("toBeRemoved", nullReturningFn);
        assertNull(r4);
        assertFalse(map.containsKey("toBeRemoved"));
        Mockito.verify(nullReturningFn, Mockito.times(1)).apply("toBeRemoved");

        // key exists with a non‑null value – ensure it stays untouched when mapping returns null
        map.put("stay", "present");
        @SuppressWarnings("unchecked")
        Function<String, String> nullFn2 = (Function<String, String>) Mockito.mock(Function.class);
        Mockito.when(nullFn2.apply("stay")).thenReturn(null);

        String r5 = map.computeIfAbsent("stay", nullFn2);
        assertEquals("present", r5);
        assertEquals("present", map.get("stay"));
        Mockito.verifyNoInteractions(nullFn2);
    }
}
