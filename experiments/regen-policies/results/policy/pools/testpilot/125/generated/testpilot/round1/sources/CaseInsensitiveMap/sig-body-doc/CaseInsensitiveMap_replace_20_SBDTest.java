package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_SBDTest {

    @Test
    public void testReplace() {
        // Arrange: create a case‑insensitive map and put a known entry
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 10);

        // Act 1: replace using a key with different case and the correct old value
        boolean firstReplaceResult = map.replace("fOO", 10, 20);

        // Assert 1: the replace should succeed and the value should be updated
        assertTrue("replace should return true when old value matches", firstReplaceResult);
        assertEquals("value should be updated to the new value", Integer.valueOf(20), map.get("FOO"));

        // Act 2: attempt to replace with a mismatching old value
        boolean secondReplaceResult = map.replace("FOO", 10, 30);

        // Assert 2: the replace should fail and the map should remain unchanged
        assertFalse("replace should return false when old value does not match", secondReplaceResult);
        assertEquals("value should remain the previously set value", Integer.valueOf(20), map.get("foo"));
    }
}
