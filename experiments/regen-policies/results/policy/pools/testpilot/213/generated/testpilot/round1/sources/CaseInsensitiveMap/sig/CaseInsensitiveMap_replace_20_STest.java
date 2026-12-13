package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_replace_20_STest {

    @Test
    public void testReplace() {
        // Create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Foo", "Bar");

        // 1. Successful replace using a different case for the key
        boolean replaced = map.replace("foo", "Bar", "Baz");
        assertTrue("replace should succeed when old value matches", replaced);
        assertEquals("Baz", map.get("FOO"));

        // 2. Replace should fail when the old value does not match
        boolean notReplaced = map.replace("FOO", "Bar", "Qux");
        assertFalse("replace should fail when old value does not match", notReplaced);
        assertEquals("Baz", map.get("foo")); // value unchanged

        // 3. Replace works with a null old value
        map.put("NullKey", null);
        boolean nullReplaced = map.replace("nullkey", null, "NotNull");
        assertTrue("replace should succeed when current value is null and oldValue is null", nullReplaced);
        assertEquals("NotNull", map.get("NULLKEY"));

        // 4. Replace returns false when the key is absent
        boolean absent = map.replace("missing", "any", "new");
        assertFalse("replace should return false for a missing key", absent);
    }
}
