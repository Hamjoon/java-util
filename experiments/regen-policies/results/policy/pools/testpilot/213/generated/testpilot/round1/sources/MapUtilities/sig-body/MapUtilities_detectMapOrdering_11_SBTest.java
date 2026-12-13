package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Tests for {@link MapUtilities#detectMapOrdering(java.util.Map)}.
 */
public class MapUtilities_detectMapOrdering_11_SBTest {

    private enum TestEnum { A, B, C }

    @Test
    public void testDetectMapOrdering() {
        // null map -> UNORDERED
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(null));

        // Direct CompactMap instance – should return its ordering
        @SuppressWarnings("unchecked")
        CompactMap<String, String> mockCompact = Mockito.mock(CompactMap.class);
        Mockito.when(mockCompact.getOrdering()).thenReturn(CompactMap.SORTED);
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(mockCompact));

        // SortedMap (TreeMap) -> SORTED
        SortedMap<String, Integer> treeMap = new TreeMap<>();
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(treeMap));

        // LinkedHashMap -> INSERTION
        LinkedHashMap<String, Integer> linkedMap = new LinkedHashMap<>();
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(linkedMap));

        // EnumMap -> INSERTION
        EnumMap<TestEnum, Integer> enumMap = new EnumMap<>(TestEnum.class);
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(enumMap));

        // Regular HashMap (no ordering) -> UNORDERED
        HashMap<String, Integer> hashMap = new HashMap<>();
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(hashMap));
    }
}
