package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#merge(Object, Object, BiFunction)}.
 */
public class CaseInsensitiveMap_merge_17_SDUTest {

    @Test
    public void testMerge() {
        // --------------------------------------------------------------------
        // 1) Merge when the key already exists (case‑insensitive match)
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 5);                     // initial entry, case "Key"

        // mock a BiFunction to verify the arguments it receives
        @SuppressWarnings("unchecked")
        BiFunction<? super Integer, ? super Integer, ? extends Integer> mockFn =
                (BiFunction<? super Integer, ? super Integer, ? extends Integer>) Mockito.mock(BiFunction.class);
        Mockito.when(mockFn.apply(5, 10)).thenReturn(15);

        // merge using a different case for the key
        Integer mergedValue = map.merge("kEy", 10, mockFn);

        // the returned value should be the result of the remapping function
        assertEquals(Integer.valueOf(15), mergedValue);
        // the map must now contain the merged value, accessible with any case
        assertEquals(Integer.valueOf(15), map.get("KEY"));
        assertEquals(Integer.valueOf(15), map.get("key"));
        // verify that the remapping function was called with the original value (5) and the new value (10)
        Mockito.verify(mockFn).apply(5, 10);

        // --------------------------------------------------------------------
        // 2) Merge when the key does NOT yet exist (case‑insensitive map should add it)
        // --------------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> emptyMap = new CaseInsensitiveMap<>();
        // a simple lambda that would sum values – it should NOT be invoked because the key is absent
        BiFunction<Integer, Integer, Integer> sumFn = (a, b) -> {
            fail("Remapping function should not be called for absent key");
            return null;
        };

        Integer insertedValue = emptyMap.merge("NewKey", 7, sumFn);
        // merge should return the supplied value when the key is absent
        assertEquals(Integer.valueOf(7), insertedValue);
        // the map now contains the entry, case‑insensitively
        assertEquals(Integer.valueOf(7), emptyMap.get("newkey"));
        assertEquals(Integer.valueOf(7), emptyMap.get("NEWKEY"));
    }
}
