package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CaseInsensitiveMap_merge_17_STest {

    @Test
    public void testMerge() {
        // 1. Merge with a key that is not present – the value should be inserted and the
        //    remapping function must NOT be invoked.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        Integer absentResult = map.merge("First", 10, (oldV, newV) -> {
            fail("Remapping function should not be called for absent key");
            return null;
        });
        assertEquals(Integer.valueOf(10), absentResult);
        assertEquals(Integer.valueOf(10), map.get("first")); // case‑insensitive get

        // 2. Merge with an existing key (different case) – the remapping function should be
        //    called with the old and the supplied values, and its result stored.
        map.put("Key", 1);
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockFunc = Mockito.mock(BiFunction.class);
        Mockito.when(mockFunc.apply(1, 2)).thenReturn(3);

        Integer presentResult = map.merge("kEy", 2, mockFunc);
        assertEquals(Integer.valueOf(3), presentResult);
        assertEquals(Integer.valueOf(3), map.get("KEY")); // verify case‑insensitivity
        Mockito.verify(mockFunc).apply(1, 2); // ensure the function was invoked exactly once

        // 3. Merge that returns null – the entry must be removed from the map.
        map.put("Remove", 5);
        Integer nullResult = map.merge("remove", 1, (oldV, newV) -> null);
        assertNull(nullResult);
        assertFalse(map.containsKey("REMOVE"));
    }
}
