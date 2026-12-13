package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_toString_12_SBTest {

    @Test
    public void testToString() {
        // 1. Empty map should return "{}"
        CompactMap<String, Object> empty = new CompactMap<>();
        assertEquals("Empty map string representation", "{}", empty.toString());

        // 2. Populate map with normal entries and verify ordering & format
        CompactMap<String, Object> map = new CompactMap<>();
        map.put("alpha", 10);
        map.put("beta", "world");
        // Expected string based on insertion order
        String expected = "{alpha=10, beta=world}";
        assertEquals("Map with two entries", expected, map.toString());

        // 3. Add a self‑reference value and verify it is rendered as "(this Map)"
        map.put("self", map);
        String withSelf = map.toString();

        // The string must still start with '{' and end with '}'
        assertTrue("String starts with '{'", withSelf.startsWith("{"));
        assertTrue("String ends with '}'", withSelf.endsWith("}"));

        // It must contain the self‑reference rendering
        assertThat("Self‑reference rendered correctly",
                withSelf, Matchers.containsString("self=(this Map)"));

        // The other entries must still be present (order may vary after insertion of self)
        // Verify each known key/value pair appears somewhere in the string.
        assertThat(withSelf, Matchers.allOf(
                Matchers.containsString("alpha=10"),
                Matchers.containsString("beta=world")
        ));

        // 4. Ensure that a key that is the map itself is also rendered as "(this Map)"
        CompactMap<Object, String> map2 = new CompactMap<>();
        map2.put(map2, "value");
        String selfKey = map2.toString();
        assertThat("Key self‑reference rendered correctly",
                selfKey, Matchers.containsString("(this Map)=value"));
    }
}
