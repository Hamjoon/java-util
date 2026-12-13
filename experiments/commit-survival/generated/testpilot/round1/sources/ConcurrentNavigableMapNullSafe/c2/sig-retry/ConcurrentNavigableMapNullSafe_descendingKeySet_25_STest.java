package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.Iterator;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingKeySet()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingKeySet_25_STest {

    @Test
    public void testDescendingKeySet() {
        // Arrange – create a backing ConcurrentNavigableMap with a known ordering
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Wrap the backing map with the null‑safe implementation
        // Explicit type arguments are required because the constructor does not allow inference.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act – obtain the descending key set view
        NavigableSet<Integer> descending = safeMap.descendingKeySet();

        // Assert – the view reflects the keys in reverse order
        assertEquals("Size of descending key set should match map size", 3, descending.size());

        Iterator<Integer> it = descending.iterator();
        assertTrue("Iterator should have first element", it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertTrue("Iterator should have second element", it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());
        assertTrue("Iterator should have third element", it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse("Iterator should be exhausted", it.hasNext());

        // The set should contain existing keys
        assertTrue("Descending set should contain key 2", descending.contains(2));

        // Removing a key via the view must remove it from the underlying map
        assertTrue("remove(2) should succeed", descending.remove(2));
        assertFalse("Map should no longer contain key 2", safeMap.containsKey(2));
        assertEquals("Size should shrink after removal", 2, descending.size());

        // Adding a key via the descending view is not supported (mirrors NavigableMap behavior)
        try {
            descending.add(4);
            fail("Adding to descendingKeySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify the remaining order is still descending
        assertThat(descending, Matchers.contains(3, 1));
    }
}
