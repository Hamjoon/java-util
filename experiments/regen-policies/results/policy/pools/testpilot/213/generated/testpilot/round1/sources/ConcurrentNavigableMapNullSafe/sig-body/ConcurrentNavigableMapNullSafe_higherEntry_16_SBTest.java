package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherEntry_16_SBTest {

    @Test
    public void testHigherEntry() {
        // Create a null‑safe concurrent navigable map and populate it with a few entries.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // 1 → higher entry should be the entry with key 2.
        Map.Entry<Integer, String> entry = map.higherEntry(1);
        assertNotNull("higherEntry(1) must not be null", entry);
        assertEquals("Key of higherEntry(1) should be 2", Integer.valueOf(2), entry.getKey());
        assertEquals("Value of higherEntry(1) should be \"two\"", "two", entry.getValue());

        // 2 → higher entry should be the entry with key 3.
        entry = map.higherEntry(2);
        assertNotNull("higherEntry(2) must not be null", entry);
        assertEquals("Key of higherEntry(2) should be 3", Integer.valueOf(3), entry.getKey());
        assertEquals("Value of higherEntry(2) should be \"three\"", "three", entry.getValue());

        // 3 → there is no higher key, so the result must be null.
        assertNull("higherEntry(3) should be null because 3 is the greatest key", map.higherEntry(3));

        // null → the implementation masks null keys with a sentinel that sorts before any real key.
        // Therefore the higher entry for null should be the first (lowest) real entry, i.e., key 1.
        entry = map.higherEntry(null);
        assertNotNull("higherEntry(null) must not be null", entry);
        assertEquals("Key of higherEntry(null) should be the lowest real key (1)", Integer.valueOf(1), entry.getKey());
        assertEquals("Value of higherEntry(null) should be \"one\"", "one", entry.getValue());
    }
}
