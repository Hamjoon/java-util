package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link CompactMap#equals(Object)} covering the different internal
 * representations (empty, single entry, compact array, and delegated Map) as
 * well as edge cases such as null and non‑Map arguments.
 */
public class CompactMap_equals_11_SBTest {

    @Test
    public void testEquals() {
        // ----- empty map ----------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertTrue("Empty map should be equal to itself", empty.equals(empty));
        assertTrue("Empty CompactMap should be equal to an empty HashMap", empty.equals(new HashMap<>()));
        assertFalse("Empty map should not be equal to null", empty.equals(null));
        assertFalse("Empty map should not be equal to a non‑Map object", empty.equals("not a map"));

        // ----- single entry map ---------------------------------------------
        CompactMap<String, Integer> one = new CompactMap<>();
        one.put("a", 1);
        Map<String, Integer> hashOne = new HashMap<>();
        hashOne.put("a", 1);
        assertTrue("Single‑entry CompactMap should equal a HashMap with same entry", one.equals(hashOne));

        CompactMap<String, Integer> oneCopy = new CompactMap<>(hashOne);
        assertTrue("Two CompactMaps with identical single entry should be equal", one.equals(oneCopy));

        Map<String, Integer> hashOneDiff = new HashMap<>();
        hashOneDiff.put("a", 2);
        assertFalse("Maps with same key but different value must not be equal", one.equals(hashOneDiff));

        // ----- two entries (compact array representation) ------------------
        CompactMap<String, Integer> two = new CompactMap<>();
        two.put("a", 1);
        two.put("b", 2);
        Map<String, Integer> hashTwo = new HashMap<>();
        hashTwo.put("a", 1);
        hashTwo.put("b", 2);
        assertTrue("CompactMap with two entries should equal a HashMap with same entries", two.equals(hashTwo));

        Map<String, Integer> hashTwoDiffKey = new HashMap<>();
        hashTwoDiffKey.put("a", 1);
        hashTwoDiffKey.put("c", 2);
        assertFalse("Maps with different keys must not be equal", two.equals(hashTwoDiffKey));

        // ----- larger map (delegated Map representation) --------------------
        CompactMap<Integer, Integer> big = new CompactMap<>();
        Map<Integer, Integer> bigHash = new HashMap<>();
        for (int i = 0; i < 10; i++) {
            big.put(i, i);
            bigHash.put(i, i);
        }
        assertTrue("Large CompactMap should delegate to its internal Map and be equal to an equivalent HashMap", big.equals(bigHash));

        // modify one entry in the comparison map
        bigHash.put(5, 55);
        assertFalse("If any entry differs, equals must return false", big.equals(bigHash));
    }
}
