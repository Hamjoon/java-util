package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link MapUtilities#getMapStructureString(Map)} covering the
 * different map‑type branches and the cycle detection logic.
 */
public class MapUtilities_getMapStructureString_10_SBTest {

    @Test
    public void testGetMapStructureString() throws Exception {
        // 1. Plain HashMap – simple name only
        Map<String, String> hash = new HashMap<>();
        assertEquals("HashMap", MapUtilities.getMapStructureString(hash));

        // 2. NavigableMap (TreeMap) – should append "(NavigableMap)"
        Map<String, String> tree = new TreeMap<>();
        assertEquals("TreeMap(NavigableMap)", MapUtilities.getMapStructureString(tree));

        // -----------------------------------------------------------------
        // 3. CompactMap whose logical value type is MAP – should follow the
        //    wrapped map (the field "val") and produce a two‑part description.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        CompactMap<String, String> compactMap = Mockito.mock(CompactMap.class);
        Mockito.when(compactMap.getOrdering()).thenReturn("INSERTION");
        Mockito.when(compactMap.getLogicalValueType())
               .thenReturn(CompactMap.LogicalValueType.MAP);

        // set the private field "val" to a real HashMap instance
        Field valField = CompactMap.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(compactMap, hash);

        String compactMapResult = MapUtilities.getMapStructureString(compactMap);
        assertEquals("CompactMap(INSERTION) -> HashMap", compactMapResult);

        // -----------------------------------------------------------------
        // 4. CompactMap whose logical value type is something other than MAP
        //    (e.g., LIST) – should stop after adding the value‑type marker.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        CompactMap<String, String> compactList = Mockito.mock(CompactMap.class);
        Mockito.when(compactList.getOrdering()).thenReturn("INSERTION");
        Mockito.when(compactList.getLogicalValueType())
               .thenReturn(CompactMap.LogicalValueType.LIST);
        // No need to set "val" – it will not be consulted.

        String compactListResult = MapUtilities.getMapStructureString(compactList);
        assertEquals("CompactMap(INSERTION) -> [LIST]", compactListResult);

        // -----------------------------------------------------------------
        // 5. TrackingMap cycle detection – two TrackingMaps wrapping each other.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TrackingMap<String, String> t1 = Mockito.mock(TrackingMap.class);
        @SuppressWarnings("unchecked")
        TrackingMap<String, String> t2 = Mockito.mock(TrackingMap.class);

        Mockito.when(t1.getWrappedMap()).thenReturn(t2);
        Mockito.when(t2.getWrappedMap()).thenReturn(t1);

        String cycleResult = MapUtilities.getMapStructureString(t1);
        // Expected: TrackingMap -> TrackingMap -> CYCLE -> TrackingMap
        assertEquals("TrackingMap -> TrackingMap -> CYCLE -> TrackingMap", cycleResult);
    }
}
