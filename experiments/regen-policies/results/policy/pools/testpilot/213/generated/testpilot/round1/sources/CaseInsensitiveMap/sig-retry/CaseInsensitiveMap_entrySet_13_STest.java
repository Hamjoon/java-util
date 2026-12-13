package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link CaseInsensitiveMap#entrySet()}.
 */
public class CaseInsensitiveMap_entrySet_13_STest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and add keys that differ only by case.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("two", 2);
        // This should replace the previous "One" entry because the map is case‑insensitive.
        map.put("ONE", 10);

        // Verify the size reflects the number of distinct case‑insensitive keys.
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals("Entry set size should be 2 (\"one\" and \"two\")", 2, entrySet.size());

        // Locate the entry whose key is case‑insensitively "one" and verify its value.
        Map.Entry<String, Integer> oneEntry = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if (e.getKey().equalsIgnoreCase("one")) {
                oneEntry = e;
                break;
            }
        }
        assertNotNull("Entry for key \"one\" must be present", oneEntry);
        assertEquals("Value for key \"one\" should be the last put value (10)", Integer.valueOf(10), oneEntry.getValue());

        // Modify the value through the entry and ensure the map reflects the change.
        oneEntry.setValue(99);
        assertEquals("Map should reflect the updated value via entry.setValue()", Integer.valueOf(99), map.get("ONE"));

        // Re‑fetch the entry to verify that the new value is now visible.
        Map.Entry<String, Integer> refreshedOneEntry = null;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            if (e.getKey().equalsIgnoreCase("one")) {
                refreshedOneEntry = e;
                break;
            }
        }
        assertNotNull("Refreshed entry for key \"one\" must be present", refreshedOneEntry);
        assertEquals("Refreshed entry should reflect the updated value", Integer.valueOf(99), refreshedOneEntry.getValue());

        // Remove the entry for key "two" via the iterator and verify the map is updated.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equalsIgnoreCase("two")) {
                it.remove(); // remove from the entry set
                break;
            }
        }
        assertFalse("Map should no longer contain key \"two\" after removal from entrySet", map.containsKey("two"));
        assertEquals("Entry set size should now be 1 after removal", 1, map.entrySet().size());
    }
}
