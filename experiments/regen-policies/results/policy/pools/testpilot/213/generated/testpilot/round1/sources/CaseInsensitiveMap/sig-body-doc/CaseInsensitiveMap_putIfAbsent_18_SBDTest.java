package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SBDTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map with String keys and Integer values
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // First insertion – key does not exist, so putIfAbsent should return null
        Integer firstResult = map.putIfAbsent("Key", 1);
        assertNull("putIfAbsent should return null when the key is absent", firstResult);
        assertEquals("Map should contain the inserted value", Integer.valueOf(1), map.get("Key"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // Second insertion – same logical key but different case
        Integer secondResult = map.putIfAbsent("kEy", 2);
        assertEquals("putIfAbsent should return the existing value when the key is present",
                     Integer.valueOf(1), secondResult);
        assertEquals("Existing value should remain unchanged", Integer.valueOf(1), map.get("KEY"));
        assertEquals("Map size should still be 1 after attempted re‑insert", 1, map.size());

        // Verify that a completely new key works as expected
        Integer thirdResult = map.putIfAbsent("AnotherKey", 3);
        assertNull("putIfAbsent should return null for a new distinct key", thirdResult);
        assertEquals("New key should be added with correct value", Integer.valueOf(3), map.get("anotherkey"));
        assertEquals("Map size should now be 2", 2, map.size());
    }
}
