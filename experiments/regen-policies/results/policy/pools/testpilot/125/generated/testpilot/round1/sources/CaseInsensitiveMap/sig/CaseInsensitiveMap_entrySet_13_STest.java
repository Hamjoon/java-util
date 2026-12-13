package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveMap_entrySet_13_STest {

    @Test
    public void testEntrySet() {
        // Create a case‑insensitive map and populate it with keys that differ only by case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 10);
        map.put("bar", 20);
        // Adding a key that differs only in case should replace the existing entry
        map.put("FOO", 30);

        // The logical size of the map must be 2 (\"Foo\"/\"FOO\" count as one key)
        assertEquals(2, map.size());

        // Retrieve the entry set and verify its size matches the map size
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals(2, entrySet.size());

        // Walk the entry set, checking keys case‑insensitively and exercising entry mutation
        boolean foundFoo = false;
        boolean foundBar = false;
        for (Map.Entry<String, Integer> entry : entrySet) {
            if (entry.getKey().equalsIgnoreCase("foo")) {
                foundFoo = true;
                // The value should be the most recent one (30)
                assertEquals(Integer.valueOf(30), entry.getValue());
                // Mutate the value via the entry; this must be reflected in the map
                entry.setValue(40);
            } else if (entry.getKey().equalsIgnoreCase("bar")) {
                foundBar = true;
                assertEquals(Integer.valueOf(20), entry.getValue());
            } else {
                fail("Unexpected key in entrySet: " + entry.getKey());
            }
        }
        assertTrue("Entry for key 'foo' not found", foundFoo);
        assertTrue("Entry for key 'bar' not found", foundBar);

        // Verify that the mutation performed through the entry is visible via the map
        assertEquals(Integer.valueOf(40), map.get("foo"));

        // Remove an entry via the iterator and confirm the map updates accordingly
        Iterator<Map.Entry<String, Integer>> iterator = entrySet.iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> entry = iterator.next();
            if (entry.getKey().equalsIgnoreCase("bar")) {
                iterator.remove();
            }
        }
        assertFalse("Map should no longer contain key 'bar'", map.containsKey("BAR"));
        assertEquals(1, map.size());
    }
}
