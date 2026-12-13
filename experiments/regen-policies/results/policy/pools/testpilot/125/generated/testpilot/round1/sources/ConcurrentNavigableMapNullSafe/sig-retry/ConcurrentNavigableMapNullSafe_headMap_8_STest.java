package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_8_STest {

    @Test
    public void testHeadMap() {
        // Set up a backing ConcurrentNavigableMap with a known ordering.
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap it with the null‑safe implementation.
        // Explicitly specify the generic arguments to avoid diamond‑operator inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // 1) Normal operation: keys less than the supplied toKey should be present.
        ConcurrentNavigableMap<Integer, String> head = safeMap.headMap(2);
        assertEquals("Head map should contain exactly one entry", 1, head.size());
        assertTrue("Head map should contain key 1", head.containsKey(1));
        assertFalse("Head map should not contain key 2", head.containsKey(2));
        assertEquals("Value for key 1 should be 'one'", "one", head.get(1));

        // 2) Mutating the head map must affect the underlying map.
        head.remove(1);
        assertFalse("After removal, backing map should no longer contain key 1", backing.containsKey(1));
        assertEquals("Backing map size should now be 2", 2, backing.size());

        // 3) Null toKey – the implementation is defined to be null‑safe, returning an empty map.
        ConcurrentNavigableMap<Integer, String> nullHead = safeMap.headMap(null);
        assertNotNull("Result should never be null", nullHead);
        assertTrue("Head map for null toKey should be empty", nullHead.isEmpty());

        // 4) Verify that the returned empty map is still a live view (operations are no‑ops but do not throw).
        nullHead.put(99, "ninety‑nine"); // should not affect the backing map
        assertFalse("Backing map must not contain key 99 after put on null head map", backing.containsKey(99));
        assertTrue("Null head map should still be empty after put attempt", nullHead.isEmpty());
    }
}
