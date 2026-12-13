package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#detectMapOrdering(Map)}.
 */
public class MapUtilities_detectMapOrdering_11_SBDTest {

    @Test
    public void testDetectMapOrdering() {
        // 1. CompactMap (mocked) – should return its own ordering
        @SuppressWarnings("unchecked")
        CompactMap<String, String> compactMock = Mockito.mock(CompactMap.class);
        Mockito.when(compactMock.getOrdering()).thenReturn(CompactMap.REVERSE);
        String orderingFromCompact = MapUtilities.detectMapOrdering(compactMock);
        assertEquals("CompactMap ordering should be taken directly from the map",
                CompactMap.REVERSE, orderingFromCompact);

        // 2. SortedMap (TreeMap) – should be reported as SORTED
        Map<Integer, Integer> treeMap = new TreeMap<>();
        String orderingFromTree = MapUtilities.detectMapOrdering(treeMap);
        assertEquals("TreeMap should be detected as SORTED",
                CompactMap.SORTED, orderingFromTree);

        // 3. Insertion‑order map (LinkedHashMap) – should be reported as INSERTION
        Map<String, String> linkedHashMap = new LinkedHashMap<>();
        String orderingFromLinked = MapUtilities.detectMapOrdering(linkedHashMap);
        assertEquals("LinkedHashMap should be detected as INSERTION",
                CompactMap.INSERTION, orderingFromLinked);

        // 4. Null map – should be reported as UNORDERED
        String orderingFromNull = MapUtilities.detectMapOrdering(null);
        assertEquals("Null map should be reported as UNORDERED",
                CompactMap.UNORDERED, orderingFromNull);
    }
}
