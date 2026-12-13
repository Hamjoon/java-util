package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorEntry_12_SBTest {

    @Test
    public void testFloorEntry() {
        // Set up an underlying ConcurrentSkipListMap with natural ordering of Strings
        ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        // Wrap it with the null‑safe view
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(internal);

        // Populate the map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 1. Exact match – floorEntry should return the entry with the same key
        Entry<String, Integer> e1 = map.floorEntry("b");
        assertNotNull("floorEntry(\"b\") should not be null", e1);
        assertEquals("Key of floorEntry(\"b\")", "b", e1.getKey());
        assertEquals("Value of floorEntry(\"b\")", Integer.valueOf(2), e1.getValue());

        // 2. Non‑existent key that lies between two existing keys – should return the lower entry
        Entry<String, Integer> e2 = map.floorEntry("bb"); // "bb" is between "b" and "c"
        assertNotNull("floorEntry(\"bb\") should not be null", e2);
        assertEquals("Key of floorEntry(\"bb\")", "b", e2.getKey());
        assertEquals("Value of floorEntry(\"bb\")", Integer.valueOf(2), e2.getValue());

        // 3. Key lower than any entry – should return null
        Entry<String, Integer> e3 = map.floorEntry("0");
        assertNull("floorEntry(\"0\") should be null because no entry is <= \"0\"", e3);

        // 4. Null key – the implementation masks null keys, which for a natural‑ordered map
        //    results in a null return because the sentinel is considered less than any real key.
        Entry<String, Integer> e4 = map.floorEntry(null);
        assertNull("floorEntry(null) should be null for a map with natural ordering", e4);
    }
}
