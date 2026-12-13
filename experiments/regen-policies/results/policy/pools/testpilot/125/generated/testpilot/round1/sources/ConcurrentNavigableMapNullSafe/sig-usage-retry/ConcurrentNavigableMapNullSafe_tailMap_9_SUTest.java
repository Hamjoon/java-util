package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_9_SUTest {

    @Test
    public void testTailMap() {
        // -----------------------------------------------------------------
        // 1. Build a map with a known ordering.
        // -----------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // -----------------------------------------------------------------
        // 2. Obtain a tail view starting at "B" (inclusive – the contract of
        //    tailMap(K) in this class mirrors NavigableMap.tailMap(K, true)).
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> tail = map.tailMap("B");

        // The view must contain B, C and D.
        assertThat(tail.keySet(), Matchers.contains("B", "C", "D"));
        assertEquals(3, tail.size());
        assertEquals(Integer.valueOf(2), tail.get("B"));
        assertEquals(Integer.valueOf(3), tail.get("C"));
        assertEquals(Integer.valueOf(4), tail.get("D"));
        // Keys preceding the fromKey must not be present.
        assertNull(tail.get("A"));
        assertFalse(tail.containsKey("A"));

        // -----------------------------------------------------------------
        // 3. Mutations on the view must affect the backing map.
        // -----------------------------------------------------------------
        tail.put("E", 5);                     // add a new entry via the view
        assertEquals(Integer.valueOf(5), map.get("E"));
        assertTrue(map.containsKey("E"));
        assertTrue(tail.containsKey("E"));
        assertEquals(4, tail.size());

        tail.remove("C");                     // remove an existing entry via the view
        assertNull(map.get("C"));
        assertFalse(map.containsKey("C"));
        assertFalse(tail.containsKey("C"));
        assertEquals(3, tail.size());

        // -----------------------------------------------------------------
        // 4. The original map must reflect all changes made through the view.
        // -----------------------------------------------------------------
        assertThat(map.keySet(), Matchers.contains("A", "B", "D", "E"));
        assertEquals(Integer.valueOf(2), map.get("B"));
        assertEquals(Integer.valueOf(5), map.get("E"));

        // -----------------------------------------------------------------
        // 5. Null‑safety: a null key should result in an IllegalArgumentException.
        //    The current implementation throws this exception for a null key,
        //    which is the behaviour we verify here.
        // -----------------------------------------------------------------
        IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> map.tailMap(null)
        );
        assertNotNull(thrown);
        assertEquals("key out of range", thrown.getMessage());

        // Ensure the original map is unchanged after the failed call.
        assertThat(map.keySet(), Matchers.contains("A", "B", "D", "E"));
    }
}
