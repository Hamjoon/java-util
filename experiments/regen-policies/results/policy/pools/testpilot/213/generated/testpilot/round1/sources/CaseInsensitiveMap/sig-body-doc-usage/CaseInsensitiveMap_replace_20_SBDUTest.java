package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_replace_20_SBDUTest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);
        map.put("NullKey", null);

        // 1. Successful replace using a different case for the key
        boolean replaced = map.replace("kEy", 1, 2);
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("Value should be updated to 2", Integer.valueOf(2), map.get("KEY"));

        // 2. Replace should fail when old value does not match
        boolean notReplaced = map.replace("key", 99, 3);
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("Existing value should remain unchanged", Integer.valueOf(2), map.get("key"));

        // 3. Replace a null value with a non‑null value
        boolean nullReplaced = map.replace("nullkey", null, 5);
        assertTrue("replace should succeed when old value is null and matches", nullReplaced);
        assertEquals("Null value should be replaced with 5", Integer.valueOf(5), map.get("NULLKEY"));

        // 4. Attempt to replace a non‑existent key – should return false and not add entry
        boolean absentReplaced = map.replace("missing", 0, 1);
        assertFalse("replace should return false for absent key", absentReplaced);
        assertFalse("Map should not contain the missing key after failed replace",
                map.containsKey("missing"));
    }
}
