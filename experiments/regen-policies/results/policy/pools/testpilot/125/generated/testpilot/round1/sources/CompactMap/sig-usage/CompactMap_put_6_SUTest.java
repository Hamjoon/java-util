package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_SUTest {

    @Test
    public void testPut() {
        // create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // initial state
        assertEquals(0, map.size());

        // put a new key – should return null and increase size
        Integer previous = map.put("alpha", 1);
        assertNull("First insertion must return null", previous);
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(1, map.size());

        // put the same key again – should return the old value and keep size unchanged
        previous = map.put("alpha", 2);
        assertEquals(Integer.valueOf(1), previous);
        assertEquals(Integer.valueOf(2), map.get("alpha"));
        assertEquals(1, map.size());

        // put a null key – CompactMap supports null keys
        previous = map.put(null, 3);
        assertNull("Inserting a null key for the first time must return null", previous);
        assertEquals(Integer.valueOf(3), map.get(null));
        assertEquals(2, map.size());

        // overwrite the null key – should return previous value
        previous = map.put(null, 4);
        assertEquals(Integer.valueOf(3), previous);
        assertEquals(Integer.valueOf(4), map.get(null));
        assertEquals(2, map.size());

        // put a null value – should store the entry and return null (no previous mapping)
        previous = map.put("beta", null);
        assertNull("Inserting a null value for a new key must return null", previous);
        assertTrue("Map must contain the key even if the value is null", map.containsKey("beta"));
        assertNull(map.get("beta"));
        assertEquals(3, map.size());

        // overwrite a null value – should return null (the previous value was null)
        previous = map.put("beta", 5);
        assertNull("Previous value was null, so put must return null", previous);
        assertEquals(Integer.valueOf(5), map.get("beta"));
        assertEquals(3, map.size());
    }
}
