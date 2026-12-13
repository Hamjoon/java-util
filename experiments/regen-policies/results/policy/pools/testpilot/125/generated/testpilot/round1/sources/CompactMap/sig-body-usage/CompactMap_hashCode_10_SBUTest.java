package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_hashCode_10_SBUTest {

    @Test
    public void testHashCode() {
        // ----- empty map ----------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty CompactMap should have hashCode 0", 0, empty.hashCode());

        // ----- single entry -------------------------------------------------
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("key", 42);
        int expectedSingle = "key".hashCode() ^ Integer.valueOf(42).hashCode();
        assertEquals("Single‑entry CompactMap hashCode mismatch", expectedSingle, single.hashCode());

        // ----- multiple entries (array‑backed) -------------------------------
        CompactMap<String, Integer> multi = new CompactMap<>();
        multi.put("a", 1);
        multi.put("b", 2);
        multi.put("c", 3);
        int expectedMulti = ("a".hashCode() ^ Integer.valueOf(1).hashCode())
                + ("b".hashCode() ^ Integer.valueOf(2).hashCode())
                + ("c".hashCode() ^ Integer.valueOf(3).hashCode());
        assertEquals("Multi‑entry CompactMap hashCode mismatch", expectedMulti, multi.hashCode());

        // ----- map‑backed (val instanceof Map) ------------------------------
        Map<String, Integer> backing = new HashMap<>();
        backing.put("x", 10);
        backing.put("y", 20);
        CompactMap<String, Integer> fromMap = new CompactMap<>(backing);
        assertEquals("CompactMap constructed from a Map should delegate hashCode", backing.hashCode(), fromMap.hashCode());

        // ----- null key / null value handling --------------------------------
        CompactMap<String, Integer> withNulls = new CompactMap<>();
        withNulls.put(null, null);
        // Objects.hashCode(null) == 0, so entry contributes 0 ^ 0 == 0
        assertEquals("CompactMap with a null key/value should have hashCode 0", 0, withNulls.hashCode());

        // ----- mixed null and non‑null entries --------------------------------
        CompactMap<String, Integer> mixed = new CompactMap<>();
        mixed.put(null, 5);
        mixed.put("z", null);
        mixed.put("p", 7);
        int expectedMixed = (0 ^ Integer.valueOf(5).hashCode())
                + ("z".hashCode() ^ 0)
                + ("p".hashCode() ^ Integer.valueOf(7).hashCode());
        assertEquals("CompactMap with mixed null/non‑null entries hashCode mismatch", expectedMixed, mixed.hashCode());
    }
}
