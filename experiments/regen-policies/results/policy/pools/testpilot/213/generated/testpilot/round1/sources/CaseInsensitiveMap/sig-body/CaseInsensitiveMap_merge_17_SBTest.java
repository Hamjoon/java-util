package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import static org.mockito.Mockito.*;

public class CaseInsensitiveMap_merge_17_SBTest {

    @Test
    public void testMerge() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // Mock a BiFunction that adds the two integers
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> remap = mock(BiFunction.class);
        when(remap.apply(anyInt(), anyInt())).thenAnswer(invocation -> {
            Integer oldVal = invocation.getArgument(0);
            Integer newVal = invocation.getArgument(1);
            return oldVal + newVal;
        });

        // 1️⃣ First merge – key is absent, value should be inserted and remap must NOT be called
        Integer firstResult = map.merge("Key", 1, remap);
        assertEquals(Integer.valueOf(1), firstResult);
        assertEquals(Integer.valueOf(1), map.get("key")); // case‑insensitive get
        verify(remap, never()).apply(anyInt(), anyInt());

        // 2️⃣ Second merge – same logical key with different case, remap should be invoked
        Integer secondResult = map.merge("kEy", 2, remap);
        assertEquals(Integer.valueOf(3), secondResult);
        assertEquals(Integer.valueOf(3), map.get("KEY")); // any case works
        assertEquals(1, map.size()); // still only one logical entry

        // Verify the remapping function was called exactly once with the expected arguments
        verify(remap, times(1)).apply(1, 2);
    }
}
