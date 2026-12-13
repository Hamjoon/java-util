package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SDUTest {

    @Test
    public void testPutIfAbsent() {
        // Create a fresh map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1. First insertion – key absent, should return null and store the value
        Integer r1 = map.putIfAbsent("Key", 1);
        assertNull("First putIfAbsent should return null when key is absent", r1);
        assertEquals("Value should be stored and retrievable with original case", Integer.valueOf(1), map.get("Key"));
        assertEquals("Value should be retrievable with different case", Integer.valueOf(1), map.get("kEy"));
        assertEquals("Value should be retrievable with upper case", Integer.valueOf(1), map.get("KEY"));

        // 2. Second insertion with a different case – key already present, should return existing value
        Integer r2 = map.putIfAbsent("kEy", 2);
        assertEquals("Second putIfAbsent should return the existing value", Integer.valueOf(1), r2);
        assertEquals("Map value must remain unchanged", Integer.valueOf(1), map.get("key"));

        // 3. Insert a null value – key absent, should return null and store null
        Integer r3 = map.putIfAbsent("Another", null);
        assertNull("putIfAbsent with null value on absent key should return null", r3);
        assertTrue("Map must contain the key after inserting null", map.containsKey("another"));
        assertNull("Stored value should be null", map.get("ANOTHER"));

        // 4. Attempt to replace the null value with a non‑null – should replace and return null
        Integer r4 = map.putIfAbsent("ANOTHER", 5);
        assertNull("putIfAbsent should return null because the previous value was null", r4);
        assertEquals("Value must be replaced after attempting to put a non‑null over a null", Integer.valueOf(5), map.get("another"));
    }
}
