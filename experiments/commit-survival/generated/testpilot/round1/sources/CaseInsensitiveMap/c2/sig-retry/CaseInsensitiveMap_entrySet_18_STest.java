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
        // Create a case‑insensitive map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        map.put("THREE", 3);
        // This put should replace the previous "One" entry because the map is case‑insensitive
        map.put("one", 10);

        // Verify logical size (3 distinct keys ignoring case)
        assertEquals("Map should contain three distinct keys ignoring case", 3, map.size());

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set size must match the map size
        assertEquals("Entry set size must equal map size", map.size(), entrySet.size());

        // Find the entry that corresponds to the key "one" (any case)
        Map.Entry<String, Integer> oneEntry = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if (e.getKey().equalsIgnoreCase("one")) {
                oneEntry = e;
                break;
            }
        }
        assertNotNull("Entry for key 'one' should be present", oneEntry);
        assertEquals("Value for key 'one' should be the last put value (10)", Integer.valueOf(10), oneEntry.getValue());

        // Modify the value via the entry and verify the map reflects the change
        Integer oldValue = oneEntry.setValue(100);
        assertEquals("setValue should return the previous value", Integer.valueOf(10), oldValue);
        assertEquals("Map should reflect the updated value", Integer.valueOf(100), map.get("ONE"));

        // Re‑obtain the entry for 'one' and verify it now reflects the new value
        Map.Entry<String, Integer> refreshedOneEntry = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if (e.getKey().equalsIgnoreCase("one")) {
                refreshedOneEntry = e;
                break;
            }
        }
        assertNotNull("Refreshed entry for key 'one' should be present", refreshedOneEntry);
        assertEquals("Refreshed entry should reflect the updated value", Integer.valueOf(100), refreshedOneEntry.getValue());

        // Ensure that the entry set is backed by the map: removing an entry removes it from the map
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        boolean removed = false;
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equalsIgnoreCase("two")) {
                it.remove();
                removed = true;
                break;
            }
        }
        assertTrue("Entry for key 'two' should have been removed", removed);
        assertFalse("Map should no longer contain key 'two'", map.containsKey("TWO"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertEquals("Entry set size should reflect removal", 2, entrySet.size());
    }
}
