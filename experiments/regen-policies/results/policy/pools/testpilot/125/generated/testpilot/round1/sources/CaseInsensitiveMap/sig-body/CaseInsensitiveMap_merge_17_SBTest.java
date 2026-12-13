package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import java.util.function.BiFunction;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#merge(Object, Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_merge_17_SBTest {

    @Test
    public void testMerge() {
        // Create a case‑insensitive map and put an initial entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1); // stored under a normalized key internally.

        // 1) Merge with an existing key using a real BiFunction (sum).
        BiFunction<Integer, Integer, Integer> sum = (oldVal, newVal) -> oldVal + newVal;
        Integer mergedValue = map.merge("kEy", 2, sum); // different case on purpose.

        // The merge should have summed the values (1 + 2 = 3).
        assertEquals(Integer.valueOf(3), mergedValue);
        // The map must now contain the merged value, accessible with any case variation.
        assertEquals(Integer.valueOf(3), map.get("KEY"));
        assertEquals(Integer.valueOf(3), map.get("key"));

        // 2) Merge with a non‑existing key; the remapping function must NOT be invoked.
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockFunction = Mockito.mock(BiFunction.class);
        // Define behaviour just in case it is called (it shouldn't be).
        Mockito.when(mockFunction.apply(Mockito.anyInt(), Mockito.anyInt())).thenReturn(99);

        Integer newValue = map.merge("AnotherKey", 5, mockFunction);

        // Since the key was absent, the supplied value should be stored unchanged.
        assertEquals(Integer.valueOf(5), newValue);
        assertEquals(Integer.valueOf(5), map.get("anotherkey"));
        // Verify that the remapping function was never called.
        Mockito.verify(mockFunction, Mockito.never()).apply(Mockito.any(), Mockito.any());
    }
}
