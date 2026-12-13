package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_9_STest {

    @Test
    public void testTailMap() {
        // Prepare a backing ConcurrentSkipListMap with a known ordering.
        ConcurrentSkipListMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);
        backing.put("d", 4);

        // Wrap it with the null‑safe implementation.
        // Explicit type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<String, Integer> nullSafeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backing);

        // 1. Normal usage – fromKey is present in the map.
        NavigableMap<String, Integer> tail = nullSafeMap.tailMap("b");
        assertEquals("Tail map should contain 3 entries (b, c, d)", 3, tail.size());
        assertTrue("Tail map must contain key 'b'", tail.containsKey("b"));
        assertTrue("Tail map must contain key 'c'", tail.containsKey("c"));
        assertTrue("Tail map must contain key 'd'", tail.containsKey("d"));
        assertFalse("Tail map must not contain key 'a'", tail.containsKey("a"));
        assertEquals(Integer.valueOf(2), tail.get("b"));
        assertEquals(Integer.valueOf(3), tail.get("c"));
        assertEquals(Integer.valueOf(4), tail.get("d"));

        // 2. Edge case – fromKey is greater than any key in the map.
        NavigableMap<String, Integer> emptyTail = nullSafeMap.tailMap("z");
        assertTrue("Tail map for a key beyond the last should be empty", emptyTail.isEmpty());

        // 3. Null key – the null‑safe implementation should return an empty map
        //    rather than throwing NullPointerException.
        NavigableMap<String, Integer> nullTail = nullSafeMap.tailMap(null);
        assertTrue("Tail map for a null key should be empty", nullTail.isEmpty());
    }
}
