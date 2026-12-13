package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_headMap_5_SUTest {

    @Test
    public void testHeadMap() {
        // -----------------------------------------------------------------
        // Setup a backing ConcurrentSkipListMap and wrap it with the
        // Null‑safe implementation.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("A", 1);
        backing.put("B", 2);
        backing.put("C", 3);
        backing.put("D", 4);

        // Explicit type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backing);

        // -----------------------------------------------------------------
        // 1. inclusive = true  → keys <= "C"
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headInc = map.headMap("C", true);
        assertEquals("Inclusive headMap should contain 3 entries", 3, headInc.size());
        assertTrue("Inclusive headMap must contain key \"C\"", headInc.containsKey("C"));
        assertThat(headInc.keySet(), contains("A", "B", "C"));

        // Removing an element through the view must affect the backing map.
        headInc.remove("B");
        assertFalse("Backing map must no longer contain \"B\" after removal via headMap view", backing.containsKey("B"));
        assertEquals("Size of backing map after removal should be 3", 3, backing.size());

        // -----------------------------------------------------------------
        // 2. inclusive = false → keys < "C"
        // -----------------------------------------------------------------
        // Re‑insert "B" for the next part of the test.
        backing.put("B", 2);
        ConcurrentNavigableMap<String, Integer> headExc = map.headMap("C", false);
        assertEquals("Exclusive headMap should contain 2 entries", 2, headExc.size());
        assertFalse("Exclusive headMap must NOT contain key \"C\"", headExc.containsKey("C"));
        assertThat(headExc.keySet(), contains("A", "B"));

        // Adding a key that violates the bound must throw IllegalArgumentException.
        try {
            headExc.put("C", 99);
            fail("Putting a key equal to the upper bound (exclusive) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // -----------------------------------------------------------------
        // 3. Null key handling – the Null‑safe wrapper must return an empty map
        //    rather than throwing NPE.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headNull = map.headMap(null, true);
        assertNotNull("headMap(null, true) must not return null", headNull);
        assertTrue("headMap(null, true) should be empty", headNull.isEmpty());

        // The returned map should also be null‑safe for mutation attempts.
        headNull.put("X", 10); // should be a no‑op, not throw
        assertFalse("Backing map must not contain the key added to a null‑key headMap", backing.containsKey("X"));
        assertEquals("Backing map size must remain unchanged after no‑op put", 4, backing.size());
    }
}
