package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_merge_17_SBDUTest {

    @Test
    public void testMerge() {
        // 1. Merge into an existing key (case‑insensitive) and verify the remapping function is used.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Abc", 10);                     // original entry

        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> remap = mock(BiFunction.class);
        when(remap.apply(10, 5)).thenReturn(15); // 10 (existing) + 5 (new) = 15

        Integer result = map.merge("aBC", 5, remap); // different case, should hit existing entry
        assertEquals(Integer.valueOf(15), result);
        assertEquals(Integer.valueOf(15), map.get("ABC")); // any case works
        assertEquals(1, map.size());

        // verify that the remapping function was invoked exactly once with the correct arguments
        verify(remap, times(1)).apply(10, 5);
        verifyNoMoreInteractions(remap);

        // 2. Merge a key that does not yet exist – the remapping function must NOT be called.
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> remapAbsent = mock(BiFunction.class);

        Integer absentResult = map.merge("NewKey", 7, remapAbsent);
        assertEquals(Integer.valueOf(7), absentResult);
        assertEquals(Integer.valueOf(7), map.get("newkey"));
        assertEquals(2, map.size());

        // verify that the remapping function was never used for the absent key
        verifyNoInteractions(remapAbsent);
    }
}
