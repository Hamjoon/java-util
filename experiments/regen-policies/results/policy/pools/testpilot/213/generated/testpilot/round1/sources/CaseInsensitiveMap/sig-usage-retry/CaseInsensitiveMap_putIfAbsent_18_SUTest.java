package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putIfAbsent_18_SUTest {

    @Test
    public void testPutIfAbsent() {
        // Create a case‑insensitive map
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // 1. Key not present – should insert and return null
        String ret1 = map.putIfAbsent("FirstKey", "value1");
        assertNull("putIfAbsent should return null when the key is absent", ret1);
        assertEquals("value1", map.get("firstkey")); // case‑insensitive get
        assertEquals(1, map.size());

        // 2. Same key with different case – should NOT replace, return existing value
        String ret2 = map.putIfAbsent("firstKEY", "newValue");
        assertEquals("putIfAbsent should return the existing value for a present key", "value1", ret2);
        assertEquals("value1", map.get("FIRSTkey")); // original value unchanged
        assertEquals(1, map.size());

        // 3. New distinct key with a null value – should insert and return null
        String ret3 = map.putIfAbsent("SecondKey", null);
        assertNull("putIfAbsent should return null when inserting a null value", ret3);
        assertTrue("Map should contain the key with a null value", map.containsKey("secondkey"));
        assertNull("The stored value should be null", map.get("SECONDKEY"));
        assertEquals(2, map.size());

        // 4. Attempt to putIfAbsent on the null‑valued key – should replace the null with the new value
        //    According to Map.putIfAbsent contract, a null existing mapping is treated as absent,
        //    so the new value is stored and null is returned.
        String ret4 = map.putIfAbsent("secondkey", "nonNull");
        assertNull("putIfAbsent should return null when the previous value was null", ret4);
        assertEquals("nonNull", map.get("SecondKey")); // value should now be the newly inserted one
        assertEquals(2, map.size());
    }
}
