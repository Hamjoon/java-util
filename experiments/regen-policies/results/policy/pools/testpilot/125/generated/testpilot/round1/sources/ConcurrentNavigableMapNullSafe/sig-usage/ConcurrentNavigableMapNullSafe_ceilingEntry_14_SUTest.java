package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_SUTest {

    @Test
    public void testCeilingEntry() {
        // Arrange – create a map with a few entries
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert – key that lies between existing keys
        Map.Entry<Integer, String> entry = map.ceilingEntry(2);
        assertNotNull("Ceiling entry for 2 should not be null", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("three", entry.getValue());

        // Act & Assert – key that exactly matches an entry
        entry = map.ceilingEntry(5);
        assertNotNull("Ceiling entry for 5 should be the entry itself", entry);
        assertEquals(Integer.valueOf(5), entry.getKey());
        assertEquals("five", entry.getValue());

        // Act & Assert – key greater than any existing key
        entry = map.ceilingEntry(6);
        assertNull("Ceiling entry for 6 should be null (no higher key)", entry);

        // Act & Assert – null key (Null‑safe behavior)
        entry = map.ceilingEntry(null);
        assertNull("Ceiling entry for null should be null (null‑safe map)", entry);
    }
}
