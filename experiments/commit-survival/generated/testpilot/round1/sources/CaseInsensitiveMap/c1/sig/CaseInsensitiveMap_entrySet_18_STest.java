package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

public class CaseInsensitiveMap_entrySet_18_STest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and add entries with varying key cases
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keytwo", 2);
        // This should replace the previous "KeyOne" entry because keys are case‑insensitive
        map.put("KEYONE", 10);

        // Verify map size reflects case‑insensitivity (2 distinct keys)
        assertEquals("Map should contain 2 distinct keys", 2, map.size());

        // Obtain the entry set view
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set should have the same size as the map
        assertEquals("Entry set size must match map size", map.size(), entrySet.size());

        // Every entry in the set must be consistent with the map's get() method
        for (Map.Entry<String, Integer> entry : entrySet) {
            assertEquals("Entry value must match map.get(key)", map.get(entry.getKey()), entry.getValue());
        }

        // The entry set must be backed by the map: adding a new mapping updates the set
        map.put("ThirdKey", 3);
        assertTrue("Entry set should reflect newly added entry", entrySet.stream()
                .anyMatch(e -> e.getKey().equalsIgnoreCase("ThirdKey") && e.getValue().equals(3)));
        assertEquals("Entry set size should now be 3", 3, entrySet.size());

        // Removing an entry via the entry set must remove it from the map as well
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equalsIgnoreCase("keytwo")) {
                it.remove(); // remove via iterator
                break;
            }
        }
        assertFalse("Map should no longer contain 'keytwo'", map.containsKey("keytwo"));
        assertEquals("Map size should be 2 after removal", 2, map.size());
        assertEquals("Entry set size should be 2 after removal", 2, entrySet.size());

        // Verify that the remaining entries are still correct
        assertTrue("Remaining entry for 'KeyOne' must be present",
                entrySet.stream().anyMatch(e -> e.getKey().equalsIgnoreCase("KeyOne") && e.getValue().equals(10)));
        assertTrue("Remaining entry for 'ThirdKey' must be present",
                entrySet.stream().anyMatch(e -> e.getKey().equalsIgnoreCase("ThirdKey") && e.getValue().equals(3)));
    }
}
