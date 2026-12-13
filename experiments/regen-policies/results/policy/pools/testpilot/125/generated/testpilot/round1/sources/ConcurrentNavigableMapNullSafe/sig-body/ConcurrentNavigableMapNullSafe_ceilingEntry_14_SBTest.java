package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_SBTest {

    @Test
    public void testCeilingEntry() {
        // Create a null‑safe concurrent navigable map and populate it with ordered keys.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Exact match – the ceiling of an existing key is that key itself.
        Map.Entry<String, Integer> entryA = map.ceilingEntry("a");
        assertNotNull("Ceiling entry for \"a\" should not be null", entryA);
        assertEquals("Key of ceiling entry for \"a\" should be \"a\"", "a", entryA.getKey());
        assertEquals("Value of ceiling entry for \"a\" should be 1", Integer.valueOf(1), entryA.getValue());

        // 2. Non‑existent key – the smallest key greater than the supplied key is returned.
        Map.Entry<String, Integer> entryB = map.ceilingEntry("b");
        assertNotNull("Ceiling entry for \"b\" should not be null", entryB);
        assertEquals("Key of ceiling entry for \"b\" should be \"c\"", "c", entryB.getKey());
        assertEquals("Value of ceiling entry for \"b\" should be 3", Integer.valueOf(3), entryB.getValue());

        // 3. Key larger than any entry – should return null.
        Map.Entry<String, Integer> entryZ = map.ceilingEntry("z");
        assertNull("Ceiling entry for \"z\" should be null because it exceeds all keys", entryZ);

        // 4. Null key – the wrapper treats null as the lowest possible key,
        //    therefore the first entry in the map should be returned.
        Map.Entry<String, Integer> entryNull = map.ceilingEntry(null);
        assertNotNull("Ceiling entry for null should not be null", entryNull);
        assertEquals("Key of ceiling entry for null should be the first key \"a\"", "a", entryNull.getKey());
        assertEquals("Value of ceiling entry for null should be 1", Integer.valueOf(1), entryNull.getValue());

        // 5. Verify that the returned entry is a live view (modifying the entry updates the map).
        entryA.setValue(10);
        assertEquals("Map should reflect the updated value for key \"a\"", Integer.valueOf(10), map.get("a"));
    }
}
