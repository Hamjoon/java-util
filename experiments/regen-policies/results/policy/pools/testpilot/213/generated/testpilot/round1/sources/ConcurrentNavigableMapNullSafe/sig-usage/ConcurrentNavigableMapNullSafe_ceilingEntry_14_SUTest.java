package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableMapNullSafe_ceilingEntry_14_SUTest {

    @Test
    public void testCeilingEntry() {
        // Arrange: create a map and populate it with a few entries
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: key that is between existing keys
        Map.Entry<Integer, String> entry = map.ceilingEntry(2);
        assertNotNull("Ceiling entry for 2 should not be null", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("three", entry.getValue());

        // Act & Assert: key that exactly matches an existing key
        entry = map.ceilingEntry(3);
        assertNotNull("Ceiling entry for 3 should not be null", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("three", entry.getValue());

        // Act & Assert: key greater than any present key – should return null
        entry = map.ceilingEntry(6);
        assertNull("Ceiling entry for 6 should be null because no key >= 6 exists", entry);

        // Act & Assert: null key – the NullSafe implementation should treat null as the
        // lowest possible key and therefore return the first entry rather than throwing NPE
        entry = map.ceilingEntry(null);
        assertNotNull("Ceiling entry for null should not be null", entry);
        assertEquals(Integer.valueOf(1), entry.getKey());
        assertEquals("one", entry.getValue());

        // Verify that the map remains unchanged after the calls
        assertThat(map.keySet(), contains(1, 3, 5));
    }
}
