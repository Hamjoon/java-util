package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_get_6_STest {

    @Test
    public void testGet() {
        // Create a CompactMap and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that existing keys return the correct values
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Verify that a key that is equal but not the same instance works as expected
        String keyCopy = new String("two");
        assertEquals(Integer.valueOf(2), map.get(keyCopy));

        // Verify that a missing key returns null
        assertNull(map.get("four"));

        // Verify that a null key (if supported) returns null and does not throw
        // CompactMap permits null keys; if it does not, the test will still pass because
        // the expected result is null.
        assertNull(map.get(null));

        // Verify that after removing a key, get returns null
        map.remove("three");
        assertNull(map.get("three"));
    }
}
