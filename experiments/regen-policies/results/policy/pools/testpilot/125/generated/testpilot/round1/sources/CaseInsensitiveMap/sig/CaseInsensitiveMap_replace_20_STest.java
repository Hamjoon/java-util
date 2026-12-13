package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_replace_20_STest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Key", "value1");

        // Successful replace: key matches case‑insensitively and old value matches
        boolean replaced = map.replace("key", "value1", "value2");
        assertTrue("replace should return true when key and old value match", replaced);
        assertEquals("value2", map.get("KEY")); // retrieval is also case‑insensitive

        // Unsuccessful replace: key matches but old value does not
        boolean notReplaced = map.replace("KEY", "wrongValue", "value3");
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("value2", map.get("key")); // value should remain unchanged

        // Unsuccessful replace: key does not exist at all
        boolean missingKey = map.replace("nonexistent", "any", "newValue");
        assertFalse("replace should return false when key is absent", missingKey);
        assertThat("map size should remain 1", map.size(), Matchers.is(1));
        assertThat("original entry should still be present", map.containsKey("key"), Matchers.is(true));
    }
}
