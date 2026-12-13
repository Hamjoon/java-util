package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_size_8_STest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveMap and verify initial size
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        assertEquals("Initial size should be 0", 0, map.size());

        // Add a key/value pair and verify size increments
        map.put("KeyOne", 1);
        assertEquals("Size should be 1 after adding first entry", 1, map.size());

        // Adding the same key with different case must not increase size
        map.put("keyone", 2);
        assertEquals("Size should remain 1 when adding duplicate key with different case", 1, map.size());
        // The value should be overwritten (case‑insensitive map replaces existing entry)
        assertEquals("Value should be overwritten by the second put", Integer.valueOf(2), map.get("KEYONE"));

        // Add a distinct key and verify size increments
        map.put("SecondKey", 3);
        assertEquals("Size should be 2 after adding a distinct key", 2, map.size());

        // Use putAll with a collection that contains a key already present (different case)
        CaseInsensitiveMap<String, Integer> other = new CaseInsensitiveMap<>();
        other.put("SECONDKEY", 4); // same logical key as "SecondKey"
        other.put("ThirdKey", 5);
        map.putAll(other);
        // "SECONDKEY" should replace existing entry, "ThirdKey" adds a new entry
        assertEquals("Size should be 3 after putAll with one new logical key", 3, map.size());
        assertEquals("Value for 'SecondKey' should be overwritten by putAll", Integer.valueOf(4), map.get("secondkey"));
        assertEquals("Value for new key should be present", Integer.valueOf(5), map.get("thirdkey"));

        // Remove a key (case‑insensitively) and verify size decrements
        map.remove("KEYONE");
        assertEquals("Size should be 2 after removing one key", 2, map.size());

        // Clear the map and verify size returns to zero
        map.clear();
        assertEquals("Size should be 0 after clear()", 0, map.size());
    }
}
