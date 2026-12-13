package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CompactMap_equals_11_SBUTest {

    @Test
    public void testEquals() {
        // ----- empty maps -----
        CompactMap<String, Integer> empty1 = new CompactMap<>();
        CompactMap<String, Integer> empty2 = new CompactMap<>();
        assertTrue("Two empty CompactMaps should be equal", empty1.equals(empty2));
        assertTrue("Empty CompactMap should equal an empty HashMap", empty1.equals(new HashMap<>()));
        assertFalse("CompactMap should not be equal to a non‑Map object", empty1.equals("not a map"));

        // ----- size == 1 -----
        CompactMap<String, String> oneEntry = new CompactMap<>();
        oneEntry.put("key", "value");
        Map<String, String> hashOne = new HashMap<>();
        hashOne.put("key", "value");
        assertTrue("CompactMap with one entry should equal a HashMap with same entry", oneEntry.equals(hashOne));

        // ----- size == 2 (compact array representation) -----
        CompactMap<String, Integer> twoEntries = new CompactMap<>();
        twoEntries.put("x", 10);
        twoEntries.put("y", 20);
        Map<String, Integer> hashTwo = new HashMap<>();
        hashTwo.put("y", 20);
        hashTwo.put("x", 10);
        assertTrue("CompactMap with two entries should equal a HashMap with same entries (order independent)", twoEntries.equals(hashTwo));

        // ----- size > 2 (delegates to internal Map) -----
        CompactMap<String, String> threeEntries = new CompactMap<>();
        threeEntries.put("k1", "v1");
        threeEntries.put("k2", "v2");
        threeEntries.put("k3", "v3");
        Map<String, String> hashThree = new HashMap<>();
        hashThree.put("k3", "v3");
        hashThree.put("k2", "v2");
        hashThree.put("k1", "v1");
        assertTrue("CompactMap with >2 entries should equal a HashMap with same entries", threeEntries.equals(hashThree));

        // ----- null values handling -----
        CompactMap<String, String> nullValueMap = new CompactMap<>();
        nullValueMap.put("n", null);
        Map<String, String> nullValueHash = new HashMap<>();
        nullValueHash.put("n", null);
        assertTrue("CompactMap with null value should equal a HashMap with same null value", nullValueMap.equals(nullValueHash));

        // ----- unequal due to missing key -----
        CompactMap<String, Integer> missingKeyMap = new CompactMap<>();
        missingKeyMap.put("a", 1);
        missingKeyMap.put("b", 2);
        Map<String, Integer> missingKeyHash = new HashMap<>();
        missingKeyHash.put("a", 1);
        assertFalse("Maps with different sizes should not be equal", missingKeyMap.equals(missingKeyHash));

        // ----- unequal due to different value -----
        missingKeyHash.put("b", 3);
        assertFalse("Maps with same keys but different values should not be equal", missingKeyMap.equals(missingKeyHash));
    }
}
