package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SBUTest {

    @Test
    public void testPutIfAbsent() {
        // Create a fresh map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1. First insertion – key with mixed case, value 1
        Integer firstResult = map.putIfAbsent("Key", 1);
        assertNull("First putIfAbsent should return null because the key was absent", firstResult);
        assertEquals(Integer.valueOf(1), map.get("key"));
        assertEquals(Integer.valueOf(1), map.get("KEY"));
        assertEquals(1, map.size());

        // 2. Second insertion – same logical key, different case, different value
        Integer secondResult = map.putIfAbsent("kEy", 2);
        assertEquals("Second putIfAbsent should return the existing value (1)", Integer.valueOf(1), secondResult);
        assertEquals("Value must remain unchanged after a failed putIfAbsent", Integer.valueOf(1), map.get("KEY"));
        assertEquals("Map size must stay the same after a failed putIfAbsent", 1, map.size());

        // 3. Insert a key with a null value
        Integer thirdResult = map.putIfAbsent("Another", null);
        assertNull("putIfAbsent should return null when inserting a null value for a new key", thirdResult);
        assertTrue("Map must contain the key after inserting a null value", map.containsKey("another"));
        assertNull("The stored value should be null", map.get("ANOTHER"));
        assertEquals(2, map.size());

        // 4. Attempt to putIfAbsent on the same key (case‑insensitive) with a non‑null value
        // According to Map.putIfAbsent contract, a null mapping is treated as absent,
        // so the new value should replace the null and the method should return null.
        Integer fourthResult = map.putIfAbsent("ANOTHER", 5);
        assertNull("putIfAbsent must return null because the previous mapping was null", fourthResult);
        assertEquals("The null value should be replaced by the new value", Integer.valueOf(5), map.get("another"));
        assertEquals("Map size must not increase when putIfAbsent replaces a null value", 2, map.size());
    }
}
