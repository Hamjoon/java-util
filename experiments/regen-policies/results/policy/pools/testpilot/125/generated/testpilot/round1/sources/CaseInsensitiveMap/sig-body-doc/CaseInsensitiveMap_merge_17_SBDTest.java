package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import org.mockito.Mockito;

/**
 * Tests for {@link CaseInsensitiveMap#merge(Object, Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_merge_17_SBDTest {

    @Test
    public void testMerge() {
        // -----------------------------------------------------------------
        // 1) Existing key (different case) – remapping function should be applied.
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 10); // original entry, key stored in normalized form

        BiFunction<Integer, Integer, Integer> sum = (oldVal, newVal) -> oldVal + newVal;

        // Use a different case for the key; map must treat it as the same entry.
        Integer mergedResult = map.merge("kEy", 5, sum);

        // The remapping function should have added the values: 10 + 5 = 15.
        assertEquals(Integer.valueOf(15), mergedResult);
        // The map must now contain the merged value under any case variation.
        assertEquals(Integer.valueOf(15), map.get("KEY"));
        assertEquals(Integer.valueOf(15), map.get("key"));
        assertEquals(Integer.valueOf(15), map.get("KeY"));

        // -----------------------------------------------------------------
        // 2) Absent key – remapping function must NOT be invoked, value stored as‑is.
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> emptyMap = new CaseInsensitiveMap<>();

        // Create a mock BiFunction to verify that it is never called.
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> mockRemapper = Mockito.mock(BiFunction.class);

        Integer absentResult = emptyMap.merge("NewKey", 7, mockRemapper);

        // Since the key was absent, the supplied value should be stored unchanged.
        assertEquals(Integer.valueOf(7), absentResult);
        assertEquals(Integer.valueOf(7), emptyMap.get("newkey"));
        assertEquals(Integer.valueOf(7), emptyMap.get("NEWKEY"));

        // Verify that the remapping function was never invoked.
        Mockito.verifyZeroInteractions(mockRemapper);
    }
}
