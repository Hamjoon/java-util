package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingMap()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingMap_26_STest {

    @Test
    public void testDescendingMap() {
        // ----- Normal (non‑null) backing map ---------------------------------
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap the backing map with the null‑safe wrapper
        // NOTE: ConcurrentNavigableMapNullSafe is not a generic class in this
        // version of the library, so we must use a raw constructor call.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe(backing);

        // Obtain the descending view
        ConcurrentNavigableMap<Integer, String> descending = safe.descendingMap();

        // 1. The view must contain the same entries as the original map
        assertEquals("size must match original", backing.size(), descending.size());
        assertEquals("value for key 3 must be 'three'", "three", descending.get(3));
        assertEquals("value for key 2 must be 'two'",   "two",   descending.get(2));
        assertEquals("value for key 1 must be 'one'",   "one",   descending.get(1));

        // 2. The iteration order must be descending (3,2,1)
        Iterator<Map.Entry<Integer, String>> it = descending.entrySet().iterator();
        assertTrue("first entry must exist", it.hasNext());
        assertEquals(Integer.valueOf(3), it.next().getKey());
        assertTrue("second entry must exist", it.hasNext());
        assertEquals(Integer.valueOf(2), it.next().getKey());
        assertTrue("third entry must exist", it.hasNext());
        assertEquals(Integer.valueOf(1), it.next().getKey());
        assertFalse("no more entries expected", it.hasNext());

        // 3. Mutations on the descending view must affect the original map
        descending.remove(2);
        assertFalse("original map must no longer contain key 2", backing.containsKey(2));
        assertFalse("safe map must no longer contain key 2", safe.containsKey(2));
        assertEquals("size after removal must be 2", 2, safe.size());

        // ----- Null backing map (null‑safe behavior) -------------------------
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMapNullSafe<Integer, String> safeNull =
                new ConcurrentNavigableMapNullSafe(null);
        ConcurrentNavigableMap<Integer, String> descendingNull = safeNull.descendingMap();

        // The descending map of a null‑backed wrapper should behave like an empty map
        assertNotNull("descending map must never be null", descendingNull);
        assertTrue("descending map of null‑backed wrapper must be empty", descendingNull.isEmpty());
        assertEquals("size must be zero", 0, descendingNull.size());

        // Operations on the empty view must not throw
        assertNull("get on empty map must return null", descendingNull.get(42));
        assertFalse("containsKey on empty map must be false", descendingNull.containsKey(42));
        assertNull("remove on empty map must return null", descendingNull.remove(42));
    }
}
