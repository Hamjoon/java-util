package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link MapUtilities#detectMapOrdering(Map)}.
 */
public class MapUtilities_detectMapOrdering_11_SDTest {

    @Test
    public void testDetectMapOrdering() {
        // Unordered map – HashMap
        Map<String, Integer> hashMap = new HashMap<>();
        assertEquals("HashMap should be reported as UNORDERED",
                CompactMap.UNORDERED,
                MapUtilities.detectMapOrdering(hashMap));

        // Insertion‑ordered map – LinkedHashMap
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        assertEquals("LinkedHashMap should be reported as INSERTION",
                CompactMap.INSERTION,
                MapUtilities.detectMapOrdering(linkedHashMap));

        // Naturally sorted map – TreeMap (ascending)
        Map<String, Integer> treeMap = new TreeMap<>();
        assertEquals("TreeMap with natural ordering should be reported as SORTED",
                CompactMap.SORTED,
                MapUtilities.detectMapOrdering(treeMap));

        // Reverse‑sorted map – TreeMap with a reverse comparator
        // MapUtilities treats any TreeMap (regardless of comparator) as SORTED.
        Map<String, Integer> reverseTreeMap = new TreeMap<>(Collections.reverseOrder());
        assertEquals("TreeMap with reverse ordering should be reported as SORTED",
                CompactMap.SORTED,
                MapUtilities.detectMapOrdering(reverseTreeMap));
    }
}
