package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.NavigableMap;

/**
 * Tests for {@link MapUtilities#getMapStructureString(Map)}.
 */
public class MapUtilities_getMapStructureString_10_SBTest {

    @Test
    public void testGetMapStructureString() {
        // 1. null map
        assertEquals("null", MapUtilities.getMapStructureString(null));

        // 2. Simple HashMap
        Map<String, String> hashMap = new HashMap<>();
        assertEquals("HashMap", MapUtilities.getMapStructureString(hashMap));

        // 3. NavigableMap (TreeMap)
        NavigableMap<String, String> treeMap = new TreeMap<>();
        assertEquals("TreeMap(NavigableMap)", MapUtilities.getMapStructureString(treeMap));

        // 4. CaseInsensitiveMap wrapping a HashMap
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<String, String> ciMap = (CaseInsensitiveMap<String, String>) Mockito.mock(CaseInsensitiveMap.class);
        Mockito.when(ciMap.getWrappedMap()).thenReturn(hashMap);
        assertEquals("CaseInsensitiveMap -> HashMap",
                MapUtilities.getMapStructureString(ciMap));

        // 5. TrackingMap wrapping a TreeMap
        @SuppressWarnings("unchecked")
        TrackingMap<String, String> trackingMap = (TrackingMap<String, String>) Mockito.mock(TrackingMap.class);
        Mockito.when(trackingMap.getWrappedMap()).thenReturn(treeMap);
        assertEquals("TrackingMap -> TreeMap(NavigableMap)",
                MapUtilities.getMapStructureString(trackingMap));

        // 6. CompactMap with non‑MAP logical value type
        @SuppressWarnings("unchecked")
        CompactMap<String, String> compactMap = (CompactMap<String, String>) Mockito.mock(CompactMap.class);
        Mockito.when(compactMap.getOrdering()).thenReturn("INSERTION");
        // Mock the LogicalValueType enum to avoid direct reference to a possibly non‑public constant
        CompactMap.LogicalValueType mockLogical = Mockito.mock(CompactMap.LogicalValueType.class);
        Mockito.when(mockLogical.name()).thenReturn("LIST");
        Mockito.when(compactMap.getLogicalValueType()).thenReturn(mockLogical);
        assertEquals("CompactMap(INSERTION) -> [LIST]",
                MapUtilities.getMapStructureString(compactMap));

        // 7. Cycle detection: CaseInsensitiveMap that wraps itself
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<String, String> cyclicCiMap = (CaseInsensitiveMap<String, String>) Mockito.mock(CaseInsensitiveMap.class);
        Mockito.when(cyclicCiMap.getWrappedMap()).thenReturn(cyclicCiMap);
        assertEquals("CaseInsensitiveMap -> CYCLE -> CaseInsensitiveMap",
                MapUtilities.getMapStructureString(cyclicCiMap));
    }
}
