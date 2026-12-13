package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_SBTest {

    @Test
    public void testCeilingEntry() {
        // Create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 0);   // null key is allowed and should be ordered after any non‑null key
        map.put("a", 1);
        map.put("b", 2);

        // 1. Exact match – the entry for "a" should be returned
        Map.Entry<String, Integer> exact = map.ceilingEntry("a");
        assertNotNull("Exact match should not be null", exact);
        assertEquals("Key should be 'a'", "a", exact.getKey());
        assertEquals("Value should be 1", Integer.valueOf(1), exact.getValue());

        // 2. Non‑existent key that falls between existing keys – should return the next higher entry ("b")
        Map.Entry<String, Integer> between = map.ceilingEntry("aa");
        assertNotNull("Between keys should return the next higher entry", between);
        assertEquals("Key should be 'b'", "b", between.getKey());
        assertEquals("Value should be 2", Integer.valueOf(2), between.getValue());

        // 3. Null key – should return the entry whose key is null
        Map.Entry<String, Integer> nullKey = map.ceilingEntry(null);
        assertNotNull("Null key should return its entry", nullKey);
        assertNull("Key should be null", nullKey.getKey());
        assertEquals("Value should be 0", Integer.valueOf(0), nullKey.getValue());

        // 4. Key greater than any existing non‑null key – should return the null‑key entry
        Map.Entry<String, Integer> beyondGreatest = map.ceilingEntry("z");
        assertNotNull("Key beyond the greatest should return the null‑key entry", beyondGreatest);
        assertNull("Returned entry should have a null key", beyondGreatest.getKey());
        assertEquals("Returned entry should have value 0", Integer.valueOf(0), beyondGreatest.getValue());
    }
}
