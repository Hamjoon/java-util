package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_9_SBTest {

    @Test
    public void testTailMap() {
        // ----- set‑up a real concurrent navigable map -----
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // ----- wrap it with the null‑safe decorator -----
        // Explicit type arguments are required because the compiler cannot infer them.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // ----- normal (non‑null) key: should behave like the underlying map -----
        ConcurrentNavigableMap<Integer, String> tail = safeMap.tailMap(2);
        // the tail map must contain keys 2 and 3, but not 1
        assertThat(tail.keySet(), Matchers.contains(2, 3));
        assertEquals("two", tail.get(2));
        assertEquals("three", tail.get(3));
        assertNull(tail.get(1));
        assertEquals(2, tail.size());

        // ----- null key: the null‑safe implementation must not throw NPE
        // and must return an empty map (as per the contract of this wrapper)
        ConcurrentNavigableMap<Integer, String> nullTail = safeMap.tailMap(null);
        assertTrue("Tail map for null key should be empty", nullTail.isEmpty());
        // also verify that the returned map is still a ConcurrentNavigableMap
        assertTrue(nullTail instanceof ConcurrentNavigableMap);
    }
}
