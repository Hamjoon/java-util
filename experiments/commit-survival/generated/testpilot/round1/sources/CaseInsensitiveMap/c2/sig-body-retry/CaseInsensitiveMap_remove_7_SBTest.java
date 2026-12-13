package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_remove_7_SBTest {

    @Test
    public void testRemove() {
        // Use a map that can accept any type of key (String and non‑String)
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();

        // Populate with String keys (case‑insensitive handling)
        map.put("Hello", 1);
        map.put("World", 2);

        // Remove using a different case – should succeed and return the associated value
        Integer removedHello = map.remove("hello");
        assertEquals(Integer.valueOf(1), removedHello);
        // The key must no longer be present, regardless of case
        assertFalse(map.containsKey("Hello"));
        assertFalse(map.containsKey("HELLO"));

        // Removing a key that does not exist should return null
        assertNull(map.remove("nonexistent"));

        // Verify that non‑String keys are handled by the underlying map unchanged
        map.put(42, 3);               // Integer key
        Integer removedIntKey = map.remove(42);
        assertEquals(Integer.valueOf(3), removedIntKey);
        assertFalse(map.containsKey(42));

        // Ensure the remaining String key is still accessible
        assertTrue(map.containsKey("World"));
        assertEquals(Integer.valueOf(2), map.get("WORLD"));
    }
}
