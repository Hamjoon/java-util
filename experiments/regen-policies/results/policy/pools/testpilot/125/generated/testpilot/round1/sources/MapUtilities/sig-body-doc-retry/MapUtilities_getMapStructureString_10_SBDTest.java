package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import org.mockito.Mockito;

public class MapUtilities_getMapStructureString_10_SBDTest {

    @Test
    public void testGetMapStructureString() {
        // 1. Null map
        assertEquals("null", MapUtilities.getMapStructureString(null));

        // 2. CompactMap whose logical value type is not MAP (e.g., LIST)
        CompactMap mockCompact = Mockito.mock(CompactMap.class);
        Mockito.when(mockCompact.getOrdering()).thenReturn("ANY");
        // Use a valid enum constant that is *not* MAP; LIST is guaranteed to exist.
        Mockito.when(mockCompact.getLogicalValueType())
               .thenReturn(CompactMap.LogicalValueType.LIST);
        String compactResult = MapUtilities.getMapStructureString(mockCompact);
        assertEquals("CompactMap(ANY) -> [LIST]", compactResult);

        // 3. CaseInsensitiveMap wrapping a plain HashMap
        CaseInsensitiveMap mockCase = Mockito.mock(CaseInsensitiveMap.class);
        Map<String, String> innerHash = new HashMap<>();
        innerHash.put("key", "value");
        Mockito.when(mockCase.getWrappedMap()).thenReturn(innerHash);
        String caseResult = MapUtilities.getMapStructureString(mockCase);
        assertEquals("CaseInsensitiveMap -> HashMap", caseResult);

        // 4. TrackingMap wrapping a TreeMap (which is a NavigableMap)
        TrackingMap mockTracking = Mockito.mock(TrackingMap.class);
        TreeMap<String, Integer> innerTree = new TreeMap<>();
        Mockito.when(mockTracking.getWrappedMap()).thenReturn(innerTree);
        String trackingResult = MapUtilities.getMapStructureString(mockTracking);
        assertEquals("TrackingMap -> TreeMap(NavigableMap)", trackingResult);

        // 5. Direct NavigableMap (TreeMap) without any wrapper
        TreeMap<String, String> directTree = new TreeMap<>();
        String navResult = MapUtilities.getMapStructureString(directTree);
        assertEquals("TreeMap(NavigableMap)", navResult);
    }
}
