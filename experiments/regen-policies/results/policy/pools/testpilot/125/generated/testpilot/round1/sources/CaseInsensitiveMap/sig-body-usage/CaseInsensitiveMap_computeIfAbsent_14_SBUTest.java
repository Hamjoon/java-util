package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_computeIfAbsent_14_SBUTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a case‑insensitive map and pre‑populate it with a key in mixed case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("AbC", 42);   // stored internally as a normalized key (e.g., lower‑cased)

        // --------------------------------------------------------------------
        // 1. When the key already exists (different case), the existing value
        //    must be returned and the mapping function must NOT be invoked.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> existingKeyFn = mock(Function.class);
        // even if the mock were called it would return 99 – we want to ensure it is never called
        when(existingKeyFn.apply(anyString())).thenReturn(99);

        Integer existingResult = map.computeIfAbsent("aBc", existingKeyFn);
        assertEquals("Existing key should return the stored value", Integer.valueOf(42), existingResult);
        // verify that the mapping function was never invoked
        verify(existingKeyFn, never()).apply(anyString());

        // --------------------------------------------------------------------
        // 2. When the key is absent, the mapping function must be invoked exactly
        //    once with the *original* key (not the normalized one) and its result
        //    stored in the map.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> absentKeyFn = mock(Function.class);
        when(absentKeyFn.apply("NeWkEy")).thenReturn(7);

        Integer absentResult = map.computeIfAbsent("NeWkEy", absentKeyFn);
        assertEquals("Absent key should return the value produced by the mapping function",
                     Integer.valueOf(7), absentResult);
        // mapping function must have been called once with the exact key we passed
        verify(absentKeyFn, times(1)).apply("NeWkEy");

        // The map must now contain the new entry, accessible with any case variation.
        assertEquals("Map should contain the newly computed entry (case‑insensitive lookup)",
                     Integer.valueOf(7), map.get("newkey"));
        assertEquals("Map should contain the newly computed entry (original case)",
                     Integer.valueOf(7), map.get("NeWkEy"));
    }
}
