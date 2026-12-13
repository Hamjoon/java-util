package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_entrySet_13_SBTest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and populate it with keys of varying case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", 3);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // 1. Size must reflect the number of distinct keys
        assertEquals("Entry set size should be 3", 3, entrySet.size());

        // 2. contains() must work case‑insensitively for String keys
        Map.Entry<String, Integer> lookupEntry = new AbstractMap.SimpleEntry<>("keyone", 1);
        assertTrue("Entry set should contain entry with key 'keyone' (different case)", entrySet.contains(lookupEntry));

        // 3. iterator() must return entries whose keys retain the original case
        boolean foundKeyOne = false, foundKeyTwo = false, foundKeyThree = false;
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            String k = e.getKey();
            Integer v = e.getValue();
            if ("KeyOne".equals(k)) {
                foundKeyOne = true;
                assertEquals(Integer.valueOf(1), v);
            } else if ("keyTwo".equals(k)) {
                foundKeyTwo = true;
                assertEquals(Integer.valueOf(2), v);
            } else if ("KEYTHREE".equals(k)) {
                foundKeyThree = true;
                assertEquals(Integer.valueOf(3), v);
            } else {
                fail("Unexpected key in entry set: " + k);
            }
        }
        assertTrue("Iterator should have returned entry with original key 'KeyOne'", foundKeyOne);
        assertTrue("Iterator should have returned entry with original key 'keyTwo'", foundKeyTwo);
        assertTrue("Iterator should have returned entry with original key 'KEYTHREE'", foundKeyThree);

        // 4. remove() via the entry set must delete the mapping (case‑insensitively)
        Map.Entry<String, Integer> toRemove = new AbstractMap.SimpleEntry<>("KEYONE", 1);
        boolean removed = entrySet.remove(toRemove);
        assertTrue("Removing entry with key 'KEYONE' should succeed", removed);
        assertEquals("Map size should be reduced to 2 after removal", 2, map.size());
        assertNull("Key 'keyone' should no longer be present", map.get("keyone"));
        assertEquals("Entry set size should now be 2", 2, entrySet.size());

        // 5. toArray() must return an array of the remaining entries
        Object[] array = entrySet.toArray();
        assertEquals("Array length should match entry set size", 2, array.length);
        for (Object obj : array) {
            assertTrue("Array elements must be Map.Entry instances", obj instanceof Map.Entry);
            @SuppressWarnings("unchecked")
            Map.Entry<String, Integer> e = (Map.Entry<String, Integer>) obj;
            // Verify that the remaining entries are the ones we expect
            String k = e.getKey();
            Integer v = e.getValue();
            if ("keyTwo".equals(k)) {
                assertEquals(Integer.valueOf(2), v);
            } else if ("KEYTHREE".equals(k)) {
                assertEquals(Integer.valueOf(3), v);
            } else {
                fail("Unexpected entry in toArray result: " + k);
            }
        }
    }
}
