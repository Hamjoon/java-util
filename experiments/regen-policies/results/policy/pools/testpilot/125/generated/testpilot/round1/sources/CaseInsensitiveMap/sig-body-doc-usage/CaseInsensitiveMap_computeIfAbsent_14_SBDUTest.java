package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.Function;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_computeIfAbsent_14_SBDUTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a case‑insensitive map and pre‑populate it with a key in mixed case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 5);               // stored as case‑insensitive

        // --------------------------------------------------------------------
        // 1. When the key already exists (different case), the mapping function
        //    must NOT be invoked and the existing value must be returned.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> existingKeyFn = mock(Function.class);
        Integer resultExisting = map.computeIfAbsent("kEy", existingKeyFn);
        assertEquals("Existing value should be returned unchanged", Integer.valueOf(5), resultExisting);
        // mapping function must never be called
        verify(existingKeyFn, never()).apply(anyString());

        // --------------------------------------------------------------------
        // 2. When the key is absent, the mapping function must be invoked with the
        //    original key (not a normalized version) and its result stored.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Function<String, Integer> absentKeyFn = mock(Function.class);
        when(absentKeyFn.apply("newKey")).thenReturn(10);

        Integer resultAbsent = map.computeIfAbsent("newKey", absentKeyFn);
        assertEquals("Mapping function result should be stored and returned", Integer.valueOf(10), resultAbsent);

        // Verify the function was called exactly once with the original key.
        verify(absentKeyFn, times(1)).apply("newKey");

        // The map must now contain the new entry and be case‑insensitive.
        assertTrue("Map should contain the new key (any case)", map.containsKey("NEWKEY"));
        assertEquals("Value retrieved with a different case should match", Integer.valueOf(10), map.get("NEWKEY"));
    }
}
