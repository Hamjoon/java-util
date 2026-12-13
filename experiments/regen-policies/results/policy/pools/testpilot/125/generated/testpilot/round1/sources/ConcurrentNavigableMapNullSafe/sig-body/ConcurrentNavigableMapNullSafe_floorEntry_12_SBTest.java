package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_floorEntry_12_SBTest {

    @Test
    public void testFloorEntry() {
        // Create a null‑safe concurrent navigable map and populate it with a null key and several
        // regular keys. The internal ordering is the natural ordering of the keys, with the
        // special handling for a null key performed by ConcurrentNavigableMapNullSafe.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, -1);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 1. Exact match – the floor entry for an existing key should be that key itself.
        Map.Entry<String, Integer> entry = map.floorEntry("b");
        assertNotNull("floorEntry should return an entry for an exact match", entry);
        assertEquals("b", entry.getKey());
        assertEquals(Integer.valueOf(2), entry.getValue());

        // 2. Between two keys – the floor entry for a key that does not exist but lies between
        //    existing keys should be the greatest key less than the supplied key.
        entry = map.floorEntry("bb"); // "bb" is between "b" and "c"
        assertNotNull("floorEntry should return the greatest key less than the supplied key", entry);
        assertEquals("b", entry.getKey());
        assertEquals(Integer.valueOf(2), entry.getValue());

        // 3. Below the smallest non‑null key – the map contains a null key which is treated as
        //    the smallest possible key. Therefore a floorEntry for a key smaller than any
        //    regular key should return the null‑key entry.
        entry = map.floorEntry("0"); // "0" is less than "a"
        assertNotNull("floorEntry should return the null‑key entry when the supplied key is smaller than any non‑null key", entry);
        assertNull("The key of the returned entry should be null", entry.getKey());
        assertEquals(Integer.valueOf(-1), entry.getValue());

        // 4. Greater than the greatest key – the floor entry should be the maximum key in the map.
        entry = map.floorEntry("z");
        assertNotNull("floorEntry should return the greatest key when the supplied key exceeds all entries", entry);
        assertEquals("c", entry.getKey());
        assertEquals(Integer.valueOf(3), entry.getValue());
    }
}
