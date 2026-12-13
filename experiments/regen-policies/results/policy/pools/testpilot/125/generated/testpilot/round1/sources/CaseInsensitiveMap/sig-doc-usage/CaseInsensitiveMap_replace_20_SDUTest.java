package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SDUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("TeSt", 10);

        // 1. Successful replace using a different case for the key
        boolean replaced = map.replace("test", 10, 20);
        assertTrue("Replace should succeed when old value matches (case‑insensitive key)", replaced);
        assertEquals("Value should be updated to the new value", Integer.valueOf(20), map.get("TEST"));

        // 2. Replace should fail when the old value does not match
        boolean notReplaced = map.replace("TEST", 10, 30);
        assertFalse("Replace must fail when the supplied old value does not equal the current value", notReplaced);
        assertEquals("Map value must remain unchanged after a failed replace", Integer.valueOf(20), map.get("test"));

        // 3. Replace on a non‑existent key must return false and not modify the map
        boolean absentReplace = map.replace("missing", 0, 1);
        assertFalse("Replace on a missing key should return false", absentReplace);
        assertNull("Map must not contain the missing key", map.get("missing"));

        // 4. Replace when the current value is null (null‑oldValue handling)
        map.put("NullKey", null);
        boolean nullReplaced = map.replace("nullkey", null, 5);
        assertTrue("Replace should succeed when the existing value is null and oldValue is null", nullReplaced);
        assertEquals("Value should be updated from null to the new value", Integer.valueOf(5), map.get("NULLKEY"));
    }
}
