package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create a fresh CompactMap instance
        CompactMap<String, Integer> map = new CompactMap<>();

        // 1. Empty map – first put should return null and store the value
        assertTrue(map.isEmpty());
        Integer previous = map.put("a", 1);
        assertNull("First insertion should return null", previous);
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(1, map.size());

        // 2. Second distinct key – still returns null
        previous = map.put("b", 2);
        assertNull("Second distinct insertion should return null", previous);
        assertEquals(Integer.valueOf(2), map.get("b"));
        assertEquals(2, map.size());

        // 3. Overwrite existing key – should return the old value
        previous = map.put("a", 3);
        assertEquals("Overwriting should return previous value", Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(3), map.get("a"));
        assertEquals(2, map.size());

        // 4. Add a third key – triggers internal transition (compact array → backing map)
        previous = map.put("c", 4);
        assertNull("Insertion of a new key after transition should return null", previous);
        assertEquals(Integer.valueOf(4), map.get("c"));
        assertEquals(3, map.size());

        // 5. Verify full content of the map
        assertThat("Map should contain all keys", map.keySet(),
                Matchers.containsInAnyOrder("a", "b", "c"));
        assertThat("Map should contain all values", map.values(),
                Matchers.containsInAnyOrder(3, 2, 4));
    }
}
