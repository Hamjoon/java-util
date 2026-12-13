package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#pollLastEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_STest {

    @Test
    public void testPollLastEntry() {
        // ----- set up a real underlying map with several entries -----
        ConcurrentNavigableMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        underlying.put(1, "one");
        underlying.put(2, "two");
        underlying.put(3, "three");

        // wrap it with the null‑safe implementation
        // Explicit type arguments are required because the class does not allow inference with the diamond operator.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        // ----- first poll: should return the highest key (3) -----
        Map.Entry<Integer, String> entry = safe.pollLastEntry();
        assertNotNull("First poll should return an entry", entry);
        assertEquals(Integer.valueOf(3), entry.getKey());
        assertEquals("three", entry.getValue());
        assertEquals("Underlying map should have one entry removed", 2, underlying.size());

        // ----- second poll: now the highest key is 2 -----
        entry = safe.pollLastEntry();
        assertNotNull("Second poll should return an entry", entry);
        assertEquals(Integer.valueOf(2), entry.getKey());
        assertEquals("two", entry.getValue());
        assertEquals("Underlying map should have another entry removed", 1, underlying.size());

        // ----- third poll: only key 1 remains -----
        entry = safe.pollLastEntry();
        assertNotNull("Third poll should return the last remaining entry", entry);
        assertEquals(Integer.valueOf(1), entry.getKey());
        assertEquals("one", entry.getValue());
        assertEquals("Underlying map should now be empty", 0, underlying.size());

        // ----- fourth poll: map is empty, should return null -----
        entry = safe.pollLastEntry();
        assertNull("Polling an empty map should return null", entry);

        // ----- null‑underlying map: should behave safely and return null -----
        ConcurrentNavigableMapNullSafe<Integer, String> safeWithNull =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        entry = safeWithNull.pollLastEntry();
        assertNull("Polling when the underlying map is null should return null", entry);
    }
}
