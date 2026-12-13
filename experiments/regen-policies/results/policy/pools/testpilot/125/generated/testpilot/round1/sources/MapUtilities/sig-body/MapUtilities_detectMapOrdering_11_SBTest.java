package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.EnumMap;
import java.util.TreeMap;
import java.util.Map;
import java.time.DayOfWeek;

public class MapUtilities_detectMapOrdering_11_SBTest {

    @Test
    public void testDetectMapOrdering() {
        // null map should be reported as UNORDERED
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(null));

        // SortedMap (TreeMap) should be reported as SORTED
        Map<String, Integer> treeMap = new TreeMap<>();
        assertEquals(CompactMap.SORTED, MapUtilities.detectMapOrdering(treeMap));

        // LinkedHashMap should be reported as INSERTION
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(linkedHashMap));

        // EnumMap should be reported as INSERTION
        Map<DayOfWeek, String> enumMap = new EnumMap<>(DayOfWeek.class);
        assertEquals(CompactMap.INSERTION, MapUtilities.detectMapOrdering(enumMap));

        // Plain HashMap (unordered) should be reported as UNORDERED
        Map<String, Integer> hashMap = new HashMap<>();
        assertEquals(CompactMap.UNORDERED, MapUtilities.detectMapOrdering(hashMap));

        // CompactMap instance should delegate to its own ordering
        @SuppressWarnings("unchecked")
        CompactMap<String, Integer> compactMock = Mockito.mock(CompactMap.class);
        Mockito.when(compactMock.getOrdering()).thenReturn("CUSTOM_ORDER");
        assertEquals("CUSTOM_ORDER", MapUtilities.detectMapOrdering(compactMock));
    }
}
