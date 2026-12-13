package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_7_SUTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // Verify the map starts empty
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // 1. Put a new entry – should return null (no previous value)
        Integer previous = map.put("alpha", 1);
        assertNull("First insertion should return null", previous);
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(1, map.size());

        // 2. Put another new entry
        previous = map.put("beta", 2);
        assertNull("Second insertion should also return null", previous);
        assertEquals(Integer.valueOf(2), map.get("beta"));
        assertEquals(2, map.size());

        // 3. Overwrite an existing key – should return the old value
        previous = map.put("alpha", 10);
        assertEquals("Overwriting should return the previous value", Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        // Size must stay the same because we replaced, not added
        assertEquals(2, map.size());

        // 4. Verify that a null key is accepted (CompactMap permits null keys)
        previous = map.put(null, 99);
        assertNull("Inserting a null key for the first time should return null", previous);
        assertEquals(Integer.valueOf(99), map.get(null));
        assertEquals(3, map.size());

        // 5. Overwrite the null key – should return the previous value
        previous = map.put(null, 100);
        assertEquals("Overwriting null key should return previous value", Integer.valueOf(99), previous);
        assertEquals(Integer.valueOf(100), map.get(null));
        // Size remains unchanged
        assertEquals(3, map.size());
    }
}
