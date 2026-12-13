package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_headMap_8_SBTest {

    @Test
    public void testHeadMap() {
        // Set up a backing ConcurrentNavigableMap with a few entries
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap it with the null‑safe implementation
        // Explicitly specify the generic types to avoid diamond inference issues
        ConcurrentNavigableMap<Integer, String> safeMap = new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // headMap(toKey) should be exclusive of toKey
        ConcurrentNavigableMap<Integer, String> head = safeMap.headMap(3);
        assertEquals("headMap should contain two entries", 2, head.size());
        assertTrue("headMap should contain key 1", head.containsKey(1));
        assertTrue("headMap should contain key 2", head.containsKey(2));
        assertFalse("headMap should not contain the toKey (3)", head.containsKey(3));

        // The view returned must be live – changes affect the original map
        head.put(0, "zero");
        assertTrue("original map should see the new entry added via headMap", safeMap.containsKey(0));
        assertEquals("zero", safeMap.get(0));
        assertTrue("backing map should also see the new entry", backing.containsKey(0));

        // headMap with a toKey lower than any existing key should be empty
        ConcurrentNavigableMap<Integer, String> emptyHead = safeMap.headMap(0);
        assertTrue("headMap with toKey less than smallest key should be empty", emptyHead.isEmpty());

        // Null keys are not allowed by the underlying ConcurrentNavigableMap;
        // the null‑safe wrapper should propagate the NPE.
        try {
            safeMap.headMap(null);
            fail("Expected NullPointerException when calling headMap(null)");
        } catch (NullPointerException expected) {
            // Expected behaviour
        }
    }
}
