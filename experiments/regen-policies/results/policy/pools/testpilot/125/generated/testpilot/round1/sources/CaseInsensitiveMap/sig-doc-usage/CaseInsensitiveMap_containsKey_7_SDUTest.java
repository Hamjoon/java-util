package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_containsKey_7_SDUTest {

    @Test
    public void testContainsKey() {
        // Create a CaseInsensitiveMap and populate it with a few entries
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Alpha", 1);
        map.put("Beta", 2);
        map.put(null, 0); // verify that null keys are handled like a normal HashMap

        // Positive checks – same case
        assertTrue("Exact case should be found", map.containsKey("Alpha"));
        assertTrue("Exact case should be found", map.containsKey("Beta"));

        // Positive checks – different case
        assertTrue("Different case should be found (lowercase)", map.containsKey("alpha"));
        assertTrue("Different case should be found (uppercase)", map.containsKey("ALPHA"));
        assertTrue("Different case should be found (mixed)", map.containsKey("bEtA"));

        // Negative checks – key not present
        assertFalse("Non‑existent key should return false", map.containsKey("Gamma"));
        assertFalse("Non‑existent key with different case should return false", map.containsKey("gAmMa"));

        // Null handling – we inserted a null key, so it should be found
        assertTrue("Null key that was inserted should be found", map.containsKey(null));

        // Null handling – when no null key is present
        CaseInsensitiveMap<String, Integer> mapWithoutNull = new CaseInsensitiveMap<>();
        mapWithoutNull.put("Delta", 4);
        assertFalse("Null key should return false when not present", mapWithoutNull.containsKey(null));

        // Non‑String key – should behave like a normal map (i.e., not found unless explicitly added)
        map.put("123", 99);
        assertFalse("Integer key not present should return false", map.containsKey(123));
        // Adding an Integer key explicitly and checking it
        map.put((String) null, 0); // just to keep map type consistent; real Integer key can't be added
        // The map only accepts String keys, so any non‑String lookup must be false
        assertFalse("Non‑String key should return false even if map contains a String with same toString", map.containsKey(123));
    }
}
