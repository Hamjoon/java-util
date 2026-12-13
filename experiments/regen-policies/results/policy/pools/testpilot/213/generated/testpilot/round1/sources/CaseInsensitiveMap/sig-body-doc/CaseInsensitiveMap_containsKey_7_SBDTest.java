package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_containsKey_7_SBDTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap and populate it with different key types
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();

        // String key – should be case‑insensitive
        map.put("Hello", 1);
        assertTrue("Exact case should be found", map.containsKey("Hello"));
        assertTrue("Lower case should be found", map.containsKey("hello"));
        assertTrue("Upper case should be found", map.containsKey("HELLO"));
        assertTrue("Mixed case should be found", map.containsKey("HeLLo"));
        assertFalse("Different string should not be found", map.containsKey("World"));

        // Non‑String key – should be compared using normal equals()
        Integer intKey = 42;
        map.put(intKey, 2);
        assertTrue("Exact Integer key should be found", map.containsKey(42));
        assertFalse("String representation of the integer should not be found", map.containsKey("42"));
        assertFalse("Different Integer should not be found", map.containsKey(43));

        // Null key – should be handled like a normal map
        map.put(null, 3);
        assertTrue("Null key should be found", map.containsKey(null));
        assertFalse("String \"null\" should not be found", map.containsKey("null"));
    }
}
