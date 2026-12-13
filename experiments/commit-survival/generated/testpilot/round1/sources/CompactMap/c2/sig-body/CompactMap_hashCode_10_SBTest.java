package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link CompactMap#hashCode()} covering the different internal
 * representations (empty, single entry, array‑backed multiple entries, and
 * delegated Map).
 */
public class CompactMap_hashCode_10_SBTest {

    @Test
    public void testHashCode() {
        // ----- empty map ----------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap should have hashCode 0", 0, empty.hashCode());

        // ----- single entry -------------------------------------------------
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("key", 42);
        int expectedSingle = ("key".hashCode()) ^ (Integer.valueOf(42).hashCode());
        assertEquals("Single‑entry CompactMap hashCode mismatch", expectedSingle, single.hashCode());

        // ----- multiple entries (array‑backed) -------------------------------
        CompactMap<String, Integer> multi = new CompactMap<>();
        multi.put("a", 1);
        multi.put("b", 2);
        int expectedMulti = ("a".hashCode() ^ Integer.valueOf(1).hashCode())
                          + ("b".hashCode() ^ Integer.valueOf(2).hashCode());
        assertEquals("Multi‑entry CompactMap hashCode mismatch", expectedMulti, multi.hashCode());

        // ----- map‑backed representation ------------------------------------
        Map<String, Integer> backing = new HashMap<>();
        backing.put("x", 10);
        backing.put("y", 20);
        CompactMap<String, Integer> fromMap = new CompactMap<>(backing);
        assertEquals("CompactMap constructed from a Map should delegate hashCode",
                     backing.hashCode(),
                     fromMap.hashCode());
    }
}
