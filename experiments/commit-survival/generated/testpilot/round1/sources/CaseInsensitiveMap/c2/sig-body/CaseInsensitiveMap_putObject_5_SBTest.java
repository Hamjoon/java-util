package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_putObject_5_SBTest {

    @Test
    public void testPutObject() {
        // Create a map that uses String keys (case‑insensitive) and String values
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // 1. Insert a String key – should be wrapped as CaseInsensitiveString
        Object previous = map.putObject("Foo", "Bar");
        // No previous value for a fresh key
        assertNull("First insertion should return null", previous);
        // Retrieval must be case‑insensitive
        assertEquals("Bar", map.get("foo"));
        assertEquals("Bar", map.get("FOO"));
        assertEquals("Bar", map.get("FoO"));

        // 2. Insert another value with a different case for the same logical key
        Object previous2 = map.putObject("FOO", "Baz");
        // The previous value should be the one associated with the logical key "foo"
        assertEquals("Bar", previous2);
        // The map now holds the new value, still reachable with any case
        assertEquals("Baz", map.get("foo"));
        assertEquals("Baz", map.get("FOO"));
        assertEquals("Baz", map.get("fOo"));

        // 3. Verify map size reflects logical keys, not physical case variations
        assertEquals("Map should contain only one logical entry for the string key", 1, map.size());

        // 4. Insert a non‑String key – should be stored unchanged
        Object previous3 = map.putObject(123, "num");
        assertNull("First insertion of non‑String key should return null", previous3);
        assertEquals("num", map.get(123));

        // 5. Update the non‑String key
        Object previous4 = map.putObject(123, "num2");
        assertEquals("num", previous4);
        assertEquals("num2", map.get(123));

        // Final size should be 2 logical entries: one case‑insensitive string key and one integer key
        assertEquals("Map should contain two logical entries", 2, map.size());
    }
}
