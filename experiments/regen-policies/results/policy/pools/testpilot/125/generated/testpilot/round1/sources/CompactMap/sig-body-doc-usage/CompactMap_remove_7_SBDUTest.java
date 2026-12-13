package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_remove_7_SBDUTest {

    @Test
    public void testRemove() {
        // ---------- 1. Remove from an empty CompactMap ----------
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertEquals("Removing from an empty map should return null", null, emptyMap.remove("any"));
        assertEquals("Size must stay 0 after remove on empty map", 0, emptyMap.size());

        // ---------- 2. Remove the sole entry (single‑entry branch) ----------
        CompactMap<String, Integer> singleMap = new CompactMap<>();
        singleMap.put("one", 1);
        assertEquals("Map should contain the inserted entry", Integer.valueOf(1), singleMap.get("one"));
        assertEquals("Removing the only entry must return its value", Integer.valueOf(1), singleMap.remove("one"));
        assertNull("Key must be gone after removal", singleMap.get("one"));
        assertEquals("Size must be 0 after removing the only entry", 0, singleMap.size());

        // ---------- 3. Remove from a compact array (2 … compactSize entries) ----------
        CompactMap<String, Integer> compactArrayMap = new CompactMap<>();
        compactArrayMap.put("a", 10);
        compactArrayMap.put("b", 20);
        // At this point the internal representation should be an Object[] (compact array)
        assertEquals("Map should have size 2", 2, compactArrayMap.size());
        assertEquals("Removing existing key 'a' must return its value", Integer.valueOf(10), compactArrayMap.remove("a"));
        assertNull("Key 'a' must no longer be present", compactArrayMap.get("a"));
        assertEquals("Remaining key 'b' must still be present", Integer.valueOf(20), compactArrayMap.get("b"));
        assertEquals("Size must be 1 after removal from compact array", 1, compactArrayMap.size());

        // ---------- 4. Remove from a regular Map (size > compactSize) ----------
        CompactMap<String, Integer> largeMap = new CompactMap<>();
        // Fill the map with more entries than the compact threshold.
        // The exact threshold is internal, but 20 entries will certainly exceed it.
        for (int i = 0; i < 20; i++) {
            largeMap.put("k" + i, i);
        }
        assertTrue("Map should be larger than compact size", largeMap.size() > 2);
        // Verify a known entry exists
        assertEquals("Value for key k5 must be present", Integer.valueOf(5), largeMap.get("k5"));
        // Remove one entry
        Integer removed = largeMap.remove("k5");
        assertEquals("Removed value must be the original one", Integer.valueOf(5), removed);
        assertNull("Key k5 must be absent after removal", largeMap.get("k5"));
        assertEquals("Size must decrease by one after removal", 19, largeMap.size());

        // ---------- 5. Removing a non‑existent key must return null and leave map unchanged ----------
        int sizeBefore = largeMap.size();
        assertNull("Removing a missing key should return null", largeMap.remove("nonexistent"));
        assertEquals("Size must stay unchanged after removing missing key", sizeBefore, largeMap.size());
    }
}
