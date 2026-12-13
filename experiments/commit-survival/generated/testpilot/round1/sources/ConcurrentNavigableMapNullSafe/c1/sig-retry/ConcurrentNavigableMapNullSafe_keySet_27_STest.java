package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.Arrays;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#keySet()}.
 */
public class ConcurrentNavigableMapNullSafe_keySet_27_STest {

    @Test
    public void testKeySet() {
        // ----- Normal (non‑null) backing map ---------------------------------
        ConcurrentSkipListMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Explicit generic type arguments are required for the constructor
        ConcurrentNavigableMapNullSafe<String, Integer> safe =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backing);
        NavigableSet<String> keys = safe.keySet();

        // basic size / content checks
        assertEquals("Key set should contain three elements", 3, keys.size());
        assertTrue("Key set should contain all inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // ordering guarantees of a NavigableSet
        assertEquals("First key should be 'a'", "a", keys.first());
        assertEquals("Last key should be 'c'", "c", keys.last());

        // removal via the set view must affect the underlying map
        assertTrue("Removing existing key should return true", keys.remove("b"));
        assertFalse("Underlying map must no longer contain removed key", backing.containsKey("b"));
        assertEquals("Key set size must shrink after removal", 2, keys.size());

        // adding a new entry through the map must be reflected in the set view
        safe.put("d", 4);
        assertTrue("Key set must reflect newly added key", keys.contains("d"));
        assertEquals("Key set size must grow after addition", 3, keys.size());

        // ----- Null backing map (null‑safe behaviour) -------------------------
        // Explicit generic type arguments are also required here
        ConcurrentNavigableMapNullSafe<String, Integer> safeNull =
                new ConcurrentNavigableMapNullSafe<String, Integer>(null);
        NavigableSet<String> nullKeys = safeNull.keySet();

        assertNotNull("Key set for null‑backed map must not be null", nullKeys);
        assertTrue("Key set for null‑backed map must be empty", nullKeys.isEmpty());

        // The set returned for a null‑backed map should be unmodifiable
        try {
            nullKeys.add("x");
            fail("Adding to key set of a null‑backed map should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
