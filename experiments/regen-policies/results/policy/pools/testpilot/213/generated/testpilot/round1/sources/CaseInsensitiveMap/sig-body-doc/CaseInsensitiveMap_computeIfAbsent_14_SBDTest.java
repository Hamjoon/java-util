package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_computeIfAbsent_14_SBDTest {

    @Test
    public void testComputeIfAbsent() {
        // Create a case‑insensitive map and pre‑populate it with a key in mixed case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);

        // Mock a mapping function that would return 2 for any key.
        @SuppressWarnings("unchecked")
        Function<String, Integer> mockFunction = mock(Function.class);
        when(mockFunction.apply(anyString())).thenReturn(2);

        // 1️⃣  Use a different case for the same logical key – the existing value must be returned
        //     and the mapping function must NOT be invoked.
        Integer resultSameKey = map.computeIfAbsent("key", mockFunction);
        assertEquals("Existing value should be returned for case‑insensitive match", Integer.valueOf(1), resultSameKey);
        verify(mockFunction, never()).apply(anyString());

        // Reset interactions for the next scenario.
        reset(mockFunction);
        // Configure the mock to return a distinct value for the new key.
        when(mockFunction.apply("NewKey")).thenReturn(3);

        // 2️⃣  Use a brand‑new key – the mapping function should be called with the original key
        //     (preserving its case) and its result stored in the map.
        Integer resultNewKey = map.computeIfAbsent("NewKey", mockFunction);
        assertEquals("Mapping function result should be stored and returned", Integer.valueOf(3), resultNewKey);

        // Verify that the function was called exactly once with the original key string.
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(mockFunction, times(1)).apply(captor.capture());
        assertEquals("Mapping function must receive the original key, not a transformed one", "NewKey", captor.getValue());

        // The map must now contain the new entry and be case‑insensitive for it as well.
        assertEquals("Map should contain the newly computed entry", Integer.valueOf(3), map.get("newkey"));
        assertEquals("Map size should be 2 after adding a new entry", 2, map.size());
    }
}
