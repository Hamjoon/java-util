package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_put_8_SBTest {

    @Test
    public void testPut() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();

        // 1. Insert a new key with mixed case – should return null (no previous value)
        Integer previous = map.put("Key", 1);
        assertNull("First insertion should return null", previous);
        assertEquals("Map should contain the inserted value", Integer.valueOf(1), map.get("Key"));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());

        // 2. Insert the same logical key with a different case – should replace the old value
        previous = map.put("key", 2);
        assertEquals("Second insertion with different case should return previous value", Integer.valueOf(1), previous);
        assertEquals("Value should be replaced with the new one", Integer.valueOf(2), map.get("KEY"));
        assertEquals("Map size should remain 1 after replacement", 1, map.size());
        assertTrue("Map should report containsKey for any case variation", map.containsKey("kEy"));

        // 3. Insert a null key – should be accepted and behave like a normal key
        previous = map.put(null, 3);
        assertNull("First null‑key insertion should return null", previous);
        assertEquals("Null key should map to the inserted value", Integer.valueOf(3), map.get(null));
        assertEquals("Map size should be 2 after adding null key", 2, map.size());

        // 4. Replace the null key value – should return the previous value and not change size
        previous = map.put(null, 4);
        assertEquals("Replacing null‑key value should return previous value", Integer.valueOf(3), previous);
        assertEquals("Null key should now map to the new value", Integer.valueOf(4), map.get(null));
        assertEquals("Map size should remain 2 after null‑key replacement", 2, map.size());
    }
}
