package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#get(Object)}.
 */
public class SealableNavigableMap_get_8_STest {

    @Test
    public void testGet() {
        // Create a mutable SealableNavigableMap and populate it
        NavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Normal retrieval
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));

        // Retrieval of a non‑existent key should return null
        assertNull(map.get("four"));

        // Retrieval with a key of the wrong type should return null (TreeMap returns null,
        // not a ClassCastException, when the key is not comparable to the map's keys)
        assertNull(map.get(123));

        // Seal the map and verify that get still works after sealing
        ((SealableNavigableMap<String, Integer>) map).seal();
        assertTrue(((SealableNavigableMap<String, Integer>) map).isSealed());

        // Values must still be accessible after sealing
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertNull(map.get("nonexistent"));
    }
}
