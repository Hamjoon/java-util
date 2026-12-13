package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SBTest {

    @Test
    public void testReplace() {
        // Arrange: create a case‑insensitive map and put an entry with mixed‑case key
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "oldValue");

        // Act 1: replace using a differently‑cased key and the correct old value
        boolean firstReplaceResult = map.replace("kEy", "oldValue", "newValue");

        // Assert 1: replace should succeed and the value should be updated
        assertTrue("replace should return true when old value matches", firstReplaceResult);
        assertEquals("newValue", map.get("KEY")); // any case works

        // Act 2: attempt to replace with a wrong old value
        boolean secondReplaceResult = map.replace("KEY", "oldValue", "anotherValue");

        // Assert 2: replace should fail and the map should retain the previous value
        assertFalse("replace should return false when old value does not match", secondReplaceResult);
        assertEquals("newValue", map.get("key")); // unchanged

        // Act 3: attempt to replace a non‑existent key
        boolean thirdReplaceResult = map.replace("missing", "whatever", "new");

        // Assert 3: replace should return false and map size stays the same
        assertFalse("replace should return false for a missing key", thirdReplaceResult);
        assertEquals(1, map.size());
    }
}
