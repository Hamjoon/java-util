package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;
import java.util.Objects;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link CompactMap#hashCode()} covering the different internal
 * representations (empty, single entry, multiple entries, and map‑backed).
 */
public class CompactMap_hashCode_10_SBTest {

    @Test
    public void testHashCode() {
        // ----- Empty map ----------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap should have hashCode 0", 0, empty.hashCode());

        // ----- Single entry map ---------------------------------------------
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("key", 42);
        int expectedSingle = Objects.hashCode("key") ^ Objects.hashCode(42);
        assertEquals("Single‑entry CompactMap hashCode mismatch", expectedSingle, single.hashCode());

        // ----- Multiple entries (array‑backed) -------------------------------
        CompactMap<String, Integer> multi = new CompactMap<>();
        multi.put("a", 1);
        multi.put("b", 2);
        multi.put("c", 3);
        int expectedMulti = 0;
        expectedMulti += Objects.hashCode("a") ^ Objects.hashCode(1);
        expectedMulti += Objects.hashCode("b") ^ Objects.hashCode(2);
        expectedMulti += Objects.hashCode("c") ^ Objects.hashCode(3);
        assertEquals("Multi‑entry CompactMap hashCode mismatch", expectedMulti, multi.hashCode());

        // ----- Map‑backed representation (more than threshold) ---------------
        // CompactMap switches to a regular Map after a certain size; we trigger it
        CompactMap<Integer, String> mapBacked = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            mapBacked.put(i, "v" + i);
        }

        // CompactMap's hashCode for the map‑backed case XOR‑accumulates the
        // entry hash codes (see CompactMap implementation).  We reproduce that
        // algorithm here to obtain the expected value.
        int expectedMapBacked = 0;
        for (Map.Entry<Integer, String> e : mapBacked.val.entrySet()) {
            expectedMapBacked ^= Objects.hashCode(e.getKey()) ^ Objects.hashCode(e.getValue());
        }

        assertEquals("Map‑backed CompactMap hashCode should match its internal algorithm",
                expectedMapBacked, mapBacked.hashCode());
    }
}
