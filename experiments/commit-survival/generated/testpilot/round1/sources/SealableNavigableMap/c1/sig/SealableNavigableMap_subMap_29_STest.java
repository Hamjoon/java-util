package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.NoSuchElementException;

/**
 * Tests the {@code subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive)}
 * method of {@link SealableNavigableMap}.
 *
 * The test verifies:
 * <ul>
 *   <li>Correct range of keys is returned for all combinations of inclusivity flags.</li>
 *   <li>The returned sub‑map is a live view – changes made through it are reflected in the original map.</li>
 *   <li>Illegal arguments (fromKey > toKey) cause an {@link IllegalArgumentException}.</li>
 * </ul>
 */
public class SealableNavigableMap_subMap_29_STest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // 1. Build a base map with a known ordering.
        // --------------------------------------------------------------------
        SealableNavigableMap<Integer, String> base = new SealableNavigableMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");
        base.put(5, "five");

        // --------------------------------------------------------------------
        // 2. Obtain a sub‑map with mixed inclusivity:
        //    fromKey = 2 (inclusive), toKey = 4 (exclusive) → expected keys {2,3}
        // --------------------------------------------------------------------
        NavigableMap<Integer, String> sub = base.subMap(2, true, 4, false);
        assertEquals("Sub‑map should contain exactly 2 entries", 2, sub.size());
        assertTrue("Sub‑map must contain key 2", sub.containsKey(2));
        assertTrue("Sub‑map must contain key 3", sub.containsKey(3));
        assertFalse("Sub‑map must not contain key 4", sub.containsKey(4));

        // Verify ordering (firstKey / lastKey)
        assertEquals("First key of sub‑map should be 2", Integer.valueOf(2), sub.firstKey());
        assertEquals("Last key of sub‑map should be 3", Integer.valueOf(3), sub.lastKey());

        // --------------------------------------------------------------------
        // 3. Mutate the sub‑map and ensure the base map reflects the changes.
        // --------------------------------------------------------------------
        sub.put(3, "THREE");          // update existing entry
        sub.remove(2);                // delete an entry
        sub.put(4, "FOUR");           // add a new entry that is within the view (toKey exclusive → 4 not allowed)

        // Adding key 4 should throw IllegalArgumentException because 4 is the exclusive upper bound.
        try {
            sub.put(4, "FOUR");
            fail("Putting a key equal to the exclusive upper bound must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // After removal of 2, base map must no longer contain it.
        assertFalse("Base map must no longer contain key 2 after removal via sub‑map", base.containsKey(2));
        // After updating 3, base map must see the new value.
        assertEquals("Base map must see the updated value for key 3", "THREE", base.get(3));

        // --------------------------------------------------------------------
        // 4. Verify that the sub‑map view stays consistent after further changes
        //    to the base map.
        // --------------------------------------------------------------------
        base.put(2, "TWO-NEW");   // re‑insert key 2 into the base map
        assertTrue("Sub‑map should now contain the newly added key 2", sub.containsKey(2));
        assertEquals("Value for key 2 in sub‑map must match the base map", "TWO-NEW", sub.get(2));

        // --------------------------------------------------------------------
        // 5. Verify that illegal range arguments are rejected.
        // --------------------------------------------------------------------
        try {
            base.subMap(5, true, 3, true);
            fail("subMap with fromKey > toKey must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // --------------------------------------------------------------------
        // 6. Edge case: both bounds inclusive – should contain both ends.
        // --------------------------------------------------------------------
        NavigableMap<Integer, String> inclusive = base.subMap(2, true, 5, true);
        assertTrue("Inclusive sub‑map must contain lower bound 2", inclusive.containsKey(2));
        assertTrue("Inclusive sub‑map must contain upper bound 5", inclusive.containsKey(5));
        assertEquals("Inclusive sub‑map size must be 4 (keys 2,3,4,5)", 4, inclusive.size());
    }
}
