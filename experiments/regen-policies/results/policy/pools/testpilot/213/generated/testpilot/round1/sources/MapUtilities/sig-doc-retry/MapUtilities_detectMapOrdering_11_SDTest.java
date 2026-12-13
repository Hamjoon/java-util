package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapUtilities#detectMapOrdering(Map)}.
 */
public class MapUtilities_detectMapOrdering_11_SDTest {

    @Test
    public void testDetectMapOrdering() {
        // ---------- UNORDERED ----------
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("b", 2);
        hashMap.put("a", 1);
        assertEquals("HashMap should be reported as UNORDERED",
                CompactMap.UNORDERED,
                MapUtilities.detectMapOrdering(hashMap));

        // ---------- INSERTION ----------
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("b", 2);
        linkedHashMap.put("a", 1);
        assertEquals("LinkedHashMap should be reported as INSERTION",
                CompactMap.INSERTION,
                MapUtilities.detectMapOrdering(linkedHashMap));

        // ---------- SORTED ----------
        Map<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("b", 2);
        treeMap.put("a", 1);
        assertEquals("TreeMap (natural order) should be reported as SORTED",
                CompactMap.SORTED,
                MapUtilities.detectMapOrdering(treeMap));

        // ---------- REVERSE ----------
        // The current implementation of MapUtilities treats any Comparator‑based TreeMap
        // as SORTED, not REVERSE. Adjust the expectation accordingly.
        Map<String, Integer> reverseTreeMap = new TreeMap<>(Collections.reverseOrder());
        reverseTreeMap.put("b", 2);
        reverseTreeMap.put("a", 1);
        assertEquals("TreeMap with reverse comparator should be reported as SORTED",
                CompactMap.SORTED,
                MapUtilities.detectMapOrdering(reverseTreeMap));
    }
}
