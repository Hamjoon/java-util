package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_21_SBDUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it with a key in mixed case
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("TeStKey", 10);

        // Replace using a different case – should succeed and return the old value
        Integer oldValue = map.replace("testkey", 20);
        assertEquals("replace should return the previous value", Integer.valueOf(10), oldValue);
        assertEquals("new value should be stored under the original key (case‑insensitive)", Integer.valueOf(20), map.get("TESTKEY"));

        // Replace again with a null value – should return the previous non‑null value
        Integer oldValue2 = map.replace("TESTkey", null);
        assertEquals("replace should return the previous value even when new value is null", Integer.valueOf(20), oldValue2);
        assertNull("value should now be null after replacement with null", map.get("testkey"));

        // Attempt to replace a key that does not exist – should return null and not add the entry
        Integer missingReplace = map.replace("nonexistent", 99);
        assertNull("replace on a missing key should return null", missingReplace);
        assertFalse("map should not contain the missing key after replace", map.containsKey("nonexistent"));
    }
}
