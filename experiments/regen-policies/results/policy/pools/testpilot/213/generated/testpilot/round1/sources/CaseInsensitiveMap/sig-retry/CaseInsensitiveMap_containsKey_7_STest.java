package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_STest {

    @Test
    public void testContainsKey() {
        // Use a raw map so we can insert non‑String keys as well.
        CaseInsensitiveMap map = new CaseInsensitiveMap();

        // 1. Normal case‑insensitive behavior for String keys.
        map.put("HelloWorld", "value1");
        assertTrue("containsKey should be true for same key with lower case", map.containsKey("helloworld"));
        assertTrue("containsKey should be true for same key with upper case", map.containsKey("HELLOWORLD"));
        assertTrue("containsKey should be true for mixed case", map.containsKey("HeLlOwOrLd"));
        assertFalse("containsKey should be false for a different key", map.containsKey("different"));

        // 2. Null key handling – the map should treat null like a normal key.
        map.put(null, "nullValue");
        assertTrue("containsKey should be true for null when null key is present", map.containsKey(null));
        assertFalse("containsKey should be false for null when null key is absent", new CaseInsensitiveMap().containsKey(null));

        // 3. Non‑String keys – they should be compared using normal Object equality.
        map.put(42, "answer");
        map.put(3.14, "pi");
        assertTrue("containsKey should be true for present Integer key", map.containsKey(42));
        assertTrue("containsKey should be true for present Double key", map.containsKey(3.14));
        assertFalse("containsKey should be false for absent Integer key", map.containsKey(43));

        // 4. Ensure a different String that is not present (even with case variations) returns false.
        assertFalse("containsKey should be false for absent String key that differs only by case", map.containsKey("HELLO_WORLD"));
    }
}
