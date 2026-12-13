package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_STest {

    @Test
    public void testContainsKey() {
        // Create a case‑insensitive map and populate it with a few entries.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("FirstKey", 1);
        map.put("SECONDKEY", 2);
        map.put("ThIrD", 3);

        // Exact case – should be found.
        assertTrue("Exact case key should be present", map.containsKey("FirstKey"));
        assertTrue("Exact case key should be present", map.containsKey("SECONDKEY"));
        assertTrue("Exact case key should be present", map.containsKey("ThIrD"));

        // Different case – should still be found because the map is case‑insensitive.
        assertTrue("Different case key should be present", map.containsKey("firstkey"));
        assertTrue("Different case key should be present", map.containsKey("secondkey"));
        assertTrue("Different case key should be present", map.containsKey("third"));
        assertTrue("Mixed case key should be present", map.containsKey("fIrStKeY"));
        assertTrue("Mixed case key should be present", map.containsKey("SeCoNdKeY"));
        assertTrue("Mixed case key should be present", map.containsKey("tHiRd"));

        // A key that was never added – should not be present.
        assertFalse("Unknown key should not be present", map.containsKey("unknown"));
        assertFalse("Null key should not be present (no null entry added)", map.containsKey(null));

        // Non‑String key – the map treats it as a normal key, so it should be absent.
        assertFalse("Non‑String key should not be present", map.containsKey(123));

        // CharSequence that is not a String but has the same characters – the current
        // implementation only normalises String instances, so this should be absent.
        assertFalse("CharSequence key with same characters should NOT be present",
                map.containsKey(new StringBuilder("FIRSTKEY")));
    }
}
