package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapUtilities#detectMapOrdering(java.util.Map)}.
 */
public class MapUtilities_detectMapOrdering_11_SBDTest {

    private enum TestEnum { ONE, TWO }

    @Test
    public void testDetectMapOrdering() {
        // 1. Null map → UNORDERED
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(null));

        // 2. Direct CompactMap instance – ordering supplied by the map itself
        @SuppressWarnings("unchecked")
        CompactMap<String, String> compactMock = Mockito.mock(CompactMap.class);
        Mockito.when(compactMock.getOrdering()).thenReturn(CompactMap.SORTED);
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(compactMock));

        // 3. SortedMap (TreeMap) → SORTED
        TreeMap<String, Integer> treeMap = new TreeMap<>();
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(treeMap));

        // 4. LinkedHashMap → INSERTION
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<>();
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(linkedHashMap));

        // 5. EnumMap (treated like LinkedHashMap for ordering) → INSERTION
        EnumMap<TestEnum, String> enumMap = new EnumMap<>(TestEnum.class);
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(enumMap));

        // 6. Unordered map (HashMap) → UNORDERED
        HashMap<String, Integer> hashMap = new HashMap<>();
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(hashMap));
    }
}
