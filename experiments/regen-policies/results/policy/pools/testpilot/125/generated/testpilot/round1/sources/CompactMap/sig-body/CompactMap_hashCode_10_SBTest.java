package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Tests for {@link CompactMap#hashCode()} covering the different internal
 * representations (empty, single entry, and multiple entries).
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
        // Compute expected hash code using the same algorithm as CompactMap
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
        // The hashCode should now be delegated to the underlying Map's hashCode
        assertEquals("Map‑backed CompactMap hashCode should equal underlying Map hashCode",
                mapBacked.val.hashCode(), mapBacked.hashCode());
    }
}
