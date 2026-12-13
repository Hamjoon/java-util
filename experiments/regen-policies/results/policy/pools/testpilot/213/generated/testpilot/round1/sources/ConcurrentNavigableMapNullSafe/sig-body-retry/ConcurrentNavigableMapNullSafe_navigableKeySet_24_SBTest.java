package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#navigableKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_navigableKeySet_24_SBTest {

    @Test
    public void testNavigableKeySet() {
        // Arrange: create a backing map with known ordering
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(3, "three");
        backing.put(1, "one");
        backing.put(2, "two");

        // Wrap the backing map with the null‑safe implementation
        // Explicit type arguments are required because the constructor does not allow inference.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act: obtain the navigable key set
        NavigableSet<Integer> keySet = safeMap.navigableKeySet();

        // Assert: the set is non‑null and contains exactly the keys in natural order
        assertNotNull("navigableKeySet() must not return null", keySet);
        assertThat("Key set should contain exactly 1,2,3 in order",
                keySet, Matchers.contains(1, 2, 3));

        // The set should be backed by the map – removing a key from the set removes it from the map
        boolean removed = keySet.remove(2);
        assertTrue("Removing an existing key should return true", removed);
        assertFalse("Map should no longer contain key 2 after removal via keySet",
                safeMap.containsKey(2));
        assertThat("Key set should now contain only 1 and 3", keySet, Matchers.contains(1, 3));

        // Adding a key via the key set is not supported (standard Map.keySet() behavior)
        try {
            keySet.add(4);
            fail("keySet.add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the underlying map is still functional after the above operations
        safeMap.put(5, "five");
        assertTrue("Map should contain newly added key 5", safeMap.containsKey(5));
        assertThat("Key set should now contain 1,3,5 in order",
                keySet, Matchers.contains(1, 3, 5));
    }
}
