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
        assertEquals("unordered", MapUtilities.detectMapOrdering(hashMap));

        // Insertion‑ordered map – LinkedHashMap
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        // MapUtilities returns "insertion" for insertion‑ordered maps
        assertEquals("insertion", MapUtilities.detectMapOrdering(linkedHashMap));

        // Naturally sorted map – TreeMap
        Map<String, Integer> treeMap = new TreeMap<>();
        assertEquals("sorted", MapUtilities.detectMapOrdering(treeMap));
    }
}
