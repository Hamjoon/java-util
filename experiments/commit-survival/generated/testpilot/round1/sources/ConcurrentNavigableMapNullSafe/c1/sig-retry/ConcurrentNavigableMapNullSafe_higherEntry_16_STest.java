package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherEntry_16_STest {

    @Test
    public void testHigherEntry() {
        // Set up a simple navigable map with a known ordering.
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "a");
        backingMap.put(2, "b");
        backingMap.put(3, "c");

        // Wrap the map with the null‑safe implementation.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe map = new ConcurrentNavigableMapNullSafe(backingMap);

        // 1) Normal case – key present, expect the next higher entry.
        @SuppressWarnings("unchecked")
        Map.Entry<Integer, String> higher = (Map.Entry<Integer, String>) map.higherEntry(1);
        assertNotNull("higherEntry(1) should not be null", higher);
        assertEquals("Key of higher entry should be 2", Integer.valueOf(2), higher.getKey());
        assertEquals("Value of higher entry should be \"b\"", "b", higher.getValue());

        // 2) Edge case – key greater than any entry, expect null.
        assertNull("higherEntry(4) should be null because no higher key exists", map.higherEntry(4));

        // 3) Null‑key handling – the implementation is null‑safe, so null should yield null.
        assertNull("higherEntry(null) should be null (null‑safe behavior)", map.higherEntry(null));
    }
}
