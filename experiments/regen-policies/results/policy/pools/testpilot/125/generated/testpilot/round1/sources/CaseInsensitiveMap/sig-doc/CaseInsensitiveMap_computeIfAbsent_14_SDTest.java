package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.function.Function;

/**
 * Tests for {@link CaseInsensitiveMap#computeIfAbsent(Object, Function)}.
 */
public class CaseInsensitiveMap_computeIfAbsent_14_SDTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a case‑insensitive map for String keys.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // -----------------------------------------------------------------
        // 1) When the key already exists (ignoring case) the mapping function
        //    must NOT be invoked and the existing value is returned.
        // -----------------------------------------------------------------
        map.put("Key", 42); // original case stored

        // Mock a mapping function – it would return the length of the key.
        @SuppressWarnings("unchecked")
        Function<String, Integer> existingKeyMapper = (Function<String, Integer>) Mockito.mock(Function.class);
        // No stubbing needed because it must never be called.

        Integer existingResult = map.computeIfAbsent("kEy", existingKeyMapper);
        assertEquals("Existing value should be returned unchanged", Integer.valueOf(42), existingResult);
        // Verify that the mapping function was never invoked.
        Mockito.verify(existingKeyMapper, Mockito.never()).apply(Mockito.anyString());

        // -----------------------------------------------------------------
        // 2) When the key is absent the mapping function must be invoked
        //    with the *original* key string, its result stored and returned.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> absentKeyMapper = (Function<String, Integer>) Mockito.mock(Function.class);
        // Return the length of the supplied key.
        Mockito.when(absentKeyMapper.apply(Mockito.anyString()))
               .thenAnswer(invocation -> {
                   String k = invocation.getArgument(0);
                   return k.length();
               });

        Integer absentResult = map.computeIfAbsent("NeWKeY", absentKeyMapper);
        assertEquals("Mapping function should return the length of the key", Integer.valueOf(6), absentResult);
        // Mapping function must have been called exactly once with the original key.
        Mockito.verify(absentKeyMapper, Mockito.times(1)).apply("NeWKeY");

        // The map must now contain the new entry and be case‑insensitive.
        assertEquals("Value must be stored and retrievable with a different case",
                     Integer.valueOf(6), map.get("newkey"));
        // The original key string should be preserved when retrieved via keySet().
        assertTrue("Original key case should be preserved in the key set",
                   map.keySet().contains("NeWKeY"));
    }
}
