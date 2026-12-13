package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_containsKey_7_SBTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap and populate it with mixed‑case keys and a null key
        // Use Object as the key type so we can store non‑String keys as well.
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put("Hello", "world");
        map.put("TeSt", "case");
        map.put(null, "nullValue");
        map.put(42, "answer"); // non‑String key

        // 1. Exact case match
        assertTrue("Exact case key should be found", map.containsKey("Hello"));
        // 2. Different case match – should be true because the map is case‑insensitive
        assertTrue("Different case key should be found", map.containsKey("hello"));
        assertTrue("Different case key should be found", map.containsKey("TEST"));
        // 3. Key that was never added – should be false
        assertFalse("Absent key should not be found", map.containsKey("missing"));
        // 4. Null key – should be true because we added a null entry
        assertTrue("Null key should be found", map.containsKey(null));
        // 5. Non‑String key – should behave like a normal map (exact match only)
        assertTrue("Non‑String key should be found", map.containsKey(42));
        assertFalse("Different non‑String key should not be found", map.containsKey(43));

        // 6. Use Hamcrest for a more expressive assertion
        assertThat("containsKey should be case‑insensitive for 'HeLLo'", map.containsKey("HeLLo"), is(true));
    }
}
