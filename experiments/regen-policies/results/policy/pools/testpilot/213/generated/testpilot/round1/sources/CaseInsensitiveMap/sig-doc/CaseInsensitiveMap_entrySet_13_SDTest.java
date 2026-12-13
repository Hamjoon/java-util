package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.Map.Entry;

public class CaseInsensitiveMap_entrySet_13_SDTest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", 3);

        // Obtain the entry set view
        Set<Entry<String, Integer>> entrySet = map.entrySet();

        // 1. Verify the size matches the number of distinct keys inserted
        assertEquals("Entry set size should be 3", 3, entrySet.size());

        // 2. Verify that each entry's key is returned in the original case used on insertion
        boolean foundKeyOne = false, foundKeyTwo = false, foundKeyThree = false;
        for (Entry<String, Integer> e : entrySet) {
            String key = e.getKey();
            Integer value = e.getValue();
            if ("KeyOne".equals(key)) {
                foundKeyOne = true;
                assertEquals(Integer.valueOf(1), value);
            } else if ("keyTwo".equals(key)) {
                foundKeyTwo = true;
                assertEquals(Integer.valueOf(2), value);
            } else if ("KEYTHREE".equals(key)) {
                foundKeyThree = true;
                assertEquals(Integer.valueOf(3), value);
            } else {
                fail("Unexpected key in entry set: " + key);
            }
        }
        assertTrue("Entry set should contain key 'KeyOne'", foundKeyOne);
        assertTrue("Entry set should contain key 'keyTwo'", foundKeyTwo);
        assertTrue("Entry set should contain key 'KEYTHREE'", foundKeyThree);

        // 3. Verify case‑insensitive lookup still works via the map
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(2), map.get("KEYTWO"));
        assertEquals(Integer.valueOf(3), map.get("keYtHrEe"));

        // 4. Modify an entry's value through the entry set and ensure the map reflects the change
        for (Entry<String, Integer> e : entrySet) {
            if ("keyTwo".equals(e.getKey())) {
                e.setValue(20);
                break;
            }
        }
        assertEquals(Integer.valueOf(20), map.get("KEYTWO"));
        // also verify the entry set reflects the new value
        boolean updated = false;
        for (Entry<String, Integer> e : entrySet) {
            if ("keyTwo".equals(e.getKey())) {
                assertEquals(Integer.valueOf(20), e.getValue());
                updated = true;
                break;
            }
        }
        assertTrue("Updated entry should be present in entry set", updated);

        // 5. Remove an entry via the iterator and confirm the map is updated accordingly
        Iterator<Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Entry<String, Integer> e = it.next();
            if ("KeyOne".equals(e.getKey())) {
                it.remove(); // remove this entry
                break;
            }
        }
        assertEquals("Map size should be reduced after removal", 2, map.size());
        assertNull("Removed key should no longer be present", map.get("keyone"));
        // entry set size must also reflect the removal
        assertEquals("Entry set size should reflect removal", 2, entrySet.size());
    }
}
