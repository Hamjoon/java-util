package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * Tests the {@code subMap(K, boolean, K, boolean)} method of {@link SealableNavigableMap}.
 */
public class SealableNavigableMap_subMap_29_SBTest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // 1. Build a backing NavigableMap with known contents.
        // --------------------------------------------------------------------
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");
        backing.put(4, "four");
        backing.put(5, "five");

        // --------------------------------------------------------------------
        // 2. Wrap it in a SealableNavigableMap that is *not* sealed.
        // --------------------------------------------------------------------
        Supplier<Boolean> notSealed = () -> Boolean.FALSE;
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(backing, notSealed);

        // --------------------------------------------------------------------
        // 3. Obtain a sub‑map from 2 (inclusive) to 4 (exclusive).
        //    Expected keys: 2, 3
        // --------------------------------------------------------------------
        NavigableMap<Integer, String> sub = sealable.subMap(2, true, 4, false);

        // --------------------------------------------------------------------
        // 4. Verify the returned map is also a SealableNavigableMap.
        // --------------------------------------------------------------------
        assertTrue("subMap should be a SealableNavigableMap", sub instanceof SealableNavigableMap);

        // --------------------------------------------------------------------
        // 5. Verify size and contents.
        // --------------------------------------------------------------------
        assertEquals("subMap should contain exactly 2 entries", 2, sub.size());
        assertTrue("subMap should contain key 2", sub.containsKey(2));
        assertTrue("subMap should contain key 3", sub.containsKey(3));
        assertFalse("subMap should not contain key 4", sub.containsKey(4));
        assertEquals("Value for key 2 should be 'two'", "two", sub.get(2));
        assertEquals("Value for key 3 should be 'three'", "three", sub.get(3));

        // --------------------------------------------------------------------
        // 6. Mutate the sub‑map and verify the change is reflected in the
        //    original SealableNavigableMap and the underlying TreeMap.
        // --------------------------------------------------------------------
        sub.put(2, "TWO");
        assertEquals("Updated value should be visible in subMap", "TWO", sub.get(2));
        assertEquals("Updated value should be visible in the original map", "TWO", sealable.get(2));
        assertEquals("Updated value should be visible in the backing map", "TWO", backing.get(2));

        // --------------------------------------------------------------------
        // 7. Remove an entry via the sub‑map and verify removal propagates.
        // --------------------------------------------------------------------
        String removed = sub.remove(3);
        assertEquals("Removed value should be 'three'", "three", removed);
        assertFalse("Key 3 should no longer be present in subMap", sub.containsKey(3));
        assertFalse("Key 3 should no longer be present in original map", sealable.containsKey(3));
        assertFalse("Key 3 should no longer be present in backing map", backing.containsKey(3));

        // --------------------------------------------------------------------
        // 8. Verify that the remaining entry (key 2) is still present,
        //    then remove it and confirm the sub‑map becomes empty.
        // --------------------------------------------------------------------
        assertTrue("Key 2 should still be present after removing key 3", sub.containsKey(2));
        assertEquals("subMap should now contain exactly 1 entry", 1, sub.size());

        String removed2 = sub.remove(2);
        assertEquals("Removed value should be 'TWO'", "TWO", removed2);
        assertFalse("Key 2 should no longer be present in subMap", sub.containsKey(2));
        assertFalse("Key 2 should no longer be present in original map", sealable.containsKey(2));
        assertFalse("Key 2 should no longer be present in backing map", backing.containsKey(2));

        // --------------------------------------------------------------------
        // 9. Verify that the bounds are still respected after all mutations.
        // --------------------------------------------------------------------
        assertTrue("subMap should be empty after removing all elements", sub.isEmpty());
        // firstKey() would throw NoSuchElementException on an empty map, so we guard it.
        try {
            sub.firstKey();
            fail("firstKey() should throw NoSuchElementException on an empty subMap");
        } catch (java.util.NoSuchElementException ignored) {
            // expected
        }
    }
}
