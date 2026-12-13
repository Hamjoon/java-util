package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactMap_get_5_SDTest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with diverse entries
        CompactMap<String, Integer> map = new CompactMap<>();

        // Normal entry
        map.put("one", 1);
        // Entry explicitly mapped to null
        map.put("two", null);
        // Null key entry (CompactMap supports null keys)
        map.put(null, 99);

        // 1. Retrieve an existing key – should return the associated value
        assertEquals(Integer.valueOf(1), map.get("one"));

        // 2. Retrieve a key that is not present – should return null
        assertNull(map.get("three"));

        // 3. Retrieve a key that is present but mapped to null – should also return null
        assertNull(map.get("two"));
        // Verify that the map indeed contains the key even though the value is null
        assertTrue(map.containsKey("two"));

        // 4. Retrieve a null key – should return the value associated with the null key
        assertEquals(Integer.valueOf(99), map.get(null));

        // 5. Retrieve using a different but equal key instance – should still return the correct value
        String equalKey = new String("one");
        assertEquals(Integer.valueOf(1), map.get(equalKey));

        // 6. Use Hamcrest to assert the map size after the operations
        assertThat(map.size(), Matchers.is(3));
    }
}
