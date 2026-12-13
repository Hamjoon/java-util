package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_higherEntry_16_SBTest {

    @Test
    public void testHigherEntry() {
        // Create a null‑safe navigable map backed by a ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map with several keys (including a null key)
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 1. higherEntry for an existing key should return the next higher key
        Entry<String, Integer> higherA = map.higherEntry("a");
        assertNotNull("higherEntry(\"a\") should not be null", higherA);
        assertEquals("higherEntry(\"a\") should have key \"b\"", "b", higherA.getKey());
        assertEquals("higherEntry(\"a\") should have value 2", Integer.valueOf(2), higherA.getValue());

        // 2. higherEntry for the greatest key should return null
        Entry<String, Integer> higherC = map.higherEntry("c");
        assertNull("higherEntry(\"c\") should be null because \"c\" is the greatest key", higherC);

        // 3. higherEntry for null should return the first non‑null key (i.e., \"a\")
        Entry<String, Integer> higherNull = map.higherEntry(null);
        assertNotNull("higherEntry(null) should not be null when a null key is present", higherNull);
        assertEquals("higherEntry(null) should return the smallest non‑null key \"a\"", "a", higherNull.getKey());
        assertEquals("higherEntry(null) should return the value associated with \"a\"", Integer.valueOf(1), higherNull.getValue());

        // 4. higherEntry for a key that does not exist but is between existing keys
        //    (e.g., \"aa\" is between \"a\" and \"b\")
        Entry<String, Integer> higherAA = map.higherEntry("aa");
        assertNotNull("higherEntry(\"aa\") should not be null", higherAA);
        assertEquals("higherEntry(\"aa\") should have key \"b\"", "b", higherAA.getKey());
        assertEquals("higherEntry(\"aa\") should have value 2", Integer.valueOf(2), higherAA.getValue());
    }
}
