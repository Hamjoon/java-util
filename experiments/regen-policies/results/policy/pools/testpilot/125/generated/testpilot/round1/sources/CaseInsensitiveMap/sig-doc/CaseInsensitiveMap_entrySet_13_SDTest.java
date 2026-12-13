package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Map.Entry;

public class CaseInsensitiveMap_entrySet_13_SDTest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);

        // Obtain the entry set view
        Set<Entry<String, Integer>> entrySet = map.entrySet();

        // The set should contain exactly two entries
        assertEquals("Entry set size should be 2", 2, entrySet.size());

        // Verify that the keys are returned in their original case
        boolean hasKeyOne = false;
        boolean hasKeyTwo = false;
        for (Entry<String, Integer> e : entrySet) {
            if ("KeyOne".equals(e.getKey())) {
                hasKeyOne = true;
                // Change the value via the entry and verify the map reflects the change
                e.setValue(10);
                assertEquals("Map should reflect updated value for 'KeyOne'", Integer.valueOf(10), map.get("keyone"));
            } else if ("keyTwo".equals(e.getKey())) {
                hasKeyTwo = true;
            }
        }
        assertTrue("Entry set should contain key 'KeyOne' in original case", hasKeyOne);
        assertTrue("Entry set should contain key 'keyTwo' in original case", hasKeyTwo);

        // Remove the entry for 'keyTwo' via the entry set and verify the map is updated
        Entry<String, Integer> entryToRemove = null;
        for (Entry<String, Integer> e : entrySet) {
            if ("keyTwo".equals(e.getKey())) {
                entryToRemove = e;
                break;
            }
        }
        assertNotNull("Entry for 'keyTwo' should be found", entryToRemove);
        boolean removed = entrySet.remove(entryToRemove);
        assertTrue("Removing entry via entrySet should succeed", removed);
        assertFalse("Map should no longer contain 'keyTwo'", map.containsKey("keyTwo"));
        assertEquals("Map size should now be 1", 1, map.size());

        // Adding a new entry to the map should be reflected in the entry set
        map.put("KEYTHREE", 3);
        assertEquals("Entry set should reflect new entry, size 2", 2, entrySet.size());
        boolean hasKeyThree = false;
        for (Entry<String, Integer> e : entrySet) {
            if ("KEYTHREE".equals(e.getKey())) {
                hasKeyThree = true;
                break;
            }
        }
        assertTrue("Entry set should contain newly added key 'KEYTHREE' in original case", hasKeyThree);
    }
}
