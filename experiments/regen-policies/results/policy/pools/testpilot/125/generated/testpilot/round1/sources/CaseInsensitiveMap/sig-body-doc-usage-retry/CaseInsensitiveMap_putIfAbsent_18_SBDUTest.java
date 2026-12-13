package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SBDUTest {

    @Test
    public void testPutIfAbsent() {
        // Create a fresh map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1. First insertion with a mixed‑case key – should succeed and return null
        Integer firstResult = map.putIfAbsent("TeStKey", 42);
        assertNull("First putIfAbsent should return null when the key is absent", firstResult);
        // The key is stored case‑insensitively
        assertEquals(Integer.valueOf(42), map.get("testkey"));
        assertEquals(Integer.valueOf(42), map.get("TESTKEY"));

        // 2. Second insertion with a different case – should NOT replace the existing value
        Integer secondResult = map.putIfAbsent("testkey", 99);
        assertEquals("When the key already exists, putIfAbsent must return the existing value",
                     Integer.valueOf(42), secondResult);
        assertEquals(Integer.valueOf(42), map.get("TESTKEY"));

        // 3. Insert a new key with a null value – should behave like a normal insertion
        Integer thirdResult = map.putIfAbsent("NullKey", null);
        assertNull("putIfAbsent should return null when the key is absent even if the value is null",
                   thirdResult);
        assertTrue("Map must contain the key after inserting a null value", map.containsKey("nullkey"));
        assertNull("The stored value should be null", map.get("NULLKEY"));

        // 4. Attempt to putIfAbsent on a key that already maps to null – should return the existing null
        //    but the map implementation treats a null mapping as absent and therefore replaces it.
        Integer fourthResult = map.putIfAbsent("NULLKEY", 5);
        assertNull("When a key already maps to null, putIfAbsent must return that null",
                   fourthResult);
        // The value is now replaced with 5 because the underlying map treats null as absent.
        assertEquals("The value should be replaced with the new non‑null value", Integer.valueOf(5), map.get("nullkey"));
    }
}
