package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class ConcurrentNavigableMapNullSafe_lastEntry_19_SBUTest {

    @Test
    public void testLastEntry() {
        // Create an empty map and verify lastEntry() returns null
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("lastEntry() on an empty map should be null", map.lastEntry());

        // Populate the map with a null key, a normal key and a null value
        map.put(null, 100);      // null key, value 100
        map.put("B", null);      // key "B", null value
        map.put("A", 1);         // key "A", value 1

        // According to the class contract, the null key is considered the highest key,
        // therefore lastEntry() should return the entry with the null key.
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull("lastEntry() should not be null after inserts", last);
        assertNull("The key of the last entry should be null", last.getKey());
        assertEquals("The value of the last entry should be 100", Integer.valueOf(100), last.getValue());

        // Remove the null key and verify that the next highest key ("B") becomes the last entry.
        map.remove(null);
        Map.Entry<String, Integer> lastAfterRemoval = map.lastEntry();
        assertNotNull("lastEntry() should not be null after removing the null key", lastAfterRemoval);
        assertEquals("The key of the new last entry should be \"B\"", "B", lastAfterRemoval.getKey());
        assertNull("The value of the new last entry should be null", lastAfterRemoval.getValue());

        // Finally, clear the map and ensure lastEntry() returns null again.
        map.clear();
        assertNull("lastEntry() on a cleared map should be null", map.lastEntry());
    }
}
