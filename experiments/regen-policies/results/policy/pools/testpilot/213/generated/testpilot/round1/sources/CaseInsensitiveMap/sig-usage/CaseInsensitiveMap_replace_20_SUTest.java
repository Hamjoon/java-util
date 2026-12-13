package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMap_replace_20_SUTest {

    @Test
    public void testReplace() {
        // Arrange: create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Key", 1);                 // normal entry
        map.put("nullKey", null);          // entry with a null value

        // Act & Assert: successful replace using a different case for the key
        boolean replaced = map.replace("kEy", 1, 2);
        assertTrue("replace should succeed when old value matches", replaced);
        assertThat(map.get("KEY"), is(2)); // value must be updated, key lookup is case‑insensitive

        // Act & Assert: replace should fail when the old value does not match
        boolean notReplaced = map.replace("key", 1, 3);
        assertFalse("replace should fail when old value does not match", notReplaced);
        assertThat(map.get("key"), is(2)); // value must remain unchanged

        // Act & Assert: replace a null value
        boolean nullReplaced = map.replace("NULLKEY", null, 5);
        assertTrue("replace should succeed when old value is null", nullReplaced);
        assertThat(map.get("nullkey"), is(5));

        // Act & Assert: replace on a non‑existent key should return false and not add anything
        boolean missingKey = map.replace("missing", 0, 1);
        assertFalse("replace should return false for a missing key", missingKey);
        assertNull("missing key should not be added to the map", map.get("missing"));
    }
}
