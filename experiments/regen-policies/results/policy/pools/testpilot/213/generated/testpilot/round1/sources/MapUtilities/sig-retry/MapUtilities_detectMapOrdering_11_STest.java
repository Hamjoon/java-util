package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.Map;

/**
 * Tests for {@link MapUtilities#detectMapOrdering(Map)}.
 */
public class MapUtilities_detectMapOrdering_11_STest {

    @Test
    public void testDetectMapOrdering() {
        // Unordered map – typical HashMap
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        String unorderedResult = MapUtilities.detectMapOrdering(hashMap);
        assertEquals("unordered", unorderedResult);

        // Insertion‑ordered map – LinkedHashMap
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("a", 1);
        linkedHashMap.put("b", 2);
        String insertionResult = MapUtilities.detectMapOrdering(linkedHashMap);
        // MapUtilities reports "insertion" for insertion‑ordered maps
        assertEquals("insertion", insertionResult);

        // Sorted map – TreeMap
        Map<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("b", 2);
        treeMap.put("a", 1);
        String sortedResult = MapUtilities.detectMapOrdering(treeMap);
        assertEquals("sorted", sortedResult);
    }
}
