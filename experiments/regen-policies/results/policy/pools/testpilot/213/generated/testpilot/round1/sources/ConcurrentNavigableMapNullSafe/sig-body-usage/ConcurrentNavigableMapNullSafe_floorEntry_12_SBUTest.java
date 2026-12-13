package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorEntry_12_SBUTest {

    @Test
    public void testFloorEntry() {
        // create a map and populate it with a few entries
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // floorEntry for an existing key should return that exact entry
        Map.Entry<Integer, String> entry = map.floorEntry(3);
        assertNotNull("floorEntry(3) should not be null", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("three", entry.getValue());

        // floorEntry for a non‑existing key should return the greatest key less than the argument
        entry = map.floorEntry(4);
        assertNotNull("floorEntry(4) should not be null", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("three", entry.getValue());

        // floorEntry for a key smaller than any entry should return null
        entry = map.floorEntry(0);
        assertNull("floorEntry(0) should be null because no key ≤ 0 exists", entry);

        // Null‑safe behaviour: a null key can be stored and retrieved
        map.put(null, "nullValue");
        entry = map.floorEntry(null);
        assertNotNull("floorEntry(null) should return the entry for the null key", entry);
        assertNull("The key of the returned entry must be null", entry.getKey());
        assertEquals("nullValue", entry.getValue());

        // After inserting a null key, floorEntry for a positive key should still return the greatest
        // non‑null key ≤ the argument (null is considered less than any non‑null key)
        entry = map.floorEntry(1);
        assertNotNull("floorEntry(1) should return the entry for key 1", entry);
        assertEquals(Integer.valueOf(1), entry.getKey());
        assertEquals("one", entry.getValue());
    }
}
