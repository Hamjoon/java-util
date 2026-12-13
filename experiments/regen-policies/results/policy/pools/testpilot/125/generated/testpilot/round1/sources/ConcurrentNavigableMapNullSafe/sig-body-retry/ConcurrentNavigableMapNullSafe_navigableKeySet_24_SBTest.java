package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests the {@code navigableKeySet()} implementation of {@link ConcurrentNavigableMapNullSafe}.
 * The method simply returns {@code keySet()}, therefore the test verifies that the returned
 * {@link NavigableSet} is correctly backed by the underlying map and reflects all mutations.
 */
public class ConcurrentNavigableMapNullSafe_navigableKeySet_24_SBTest {

    @Test
    public void testNavigableKeySet() {
        // --------------------------------------------------------------------
        // Arrange – create a real concurrent navigable map and wrap it.
        // --------------------------------------------------------------------
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");

        // Explicit type arguments are required for the wrapper constructor.
        ConcurrentNavigableMapNullSafe<Integer, String> wrapper =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // --------------------------------------------------------------------
        // Act – obtain the navigable key set from the wrapper.
        // --------------------------------------------------------------------
        NavigableSet<Integer> keySet = wrapper.navigableKeySet();

        // --------------------------------------------------------------------
        // Assert – basic contract checks.
        // --------------------------------------------------------------------
        assertNotNull("navigableKeySet() must not return null", keySet);
        assertThat("Returned set should be a NavigableSet", keySet, Matchers.instanceOf(NavigableSet.class));

        // The set must contain the keys that were put into the backing map.
        assertTrue("Key set should contain key 1", keySet.contains(1));
        assertTrue("Key set should contain key 2", keySet.contains(2));
        assertEquals("First key should be 1", Integer.valueOf(1), keySet.first());
        assertEquals("Last key should be 2", Integer.valueOf(2), keySet.last());

        // --------------------------------------------------------------------
        // Mutate via the key set and verify the wrapper map reflects the change.
        // --------------------------------------------------------------------
        assertTrue("Removing key 1 via the key set should succeed", keySet.remove(1));
        assertFalse("Wrapper map should no longer contain key 1", wrapper.containsKey(1));
        assertEquals("Map size should be reduced to 1", 1, wrapper.size());

        // --------------------------------------------------------------------
        // Mutate via the wrapper map and verify the key set reflects the change.
        // --------------------------------------------------------------------
        wrapper.put(3, "three");
        assertTrue("Key set should now contain newly added key 3", keySet.contains(3));
        assertEquals("First key should now be 2", Integer.valueOf(2), keySet.first());
        assertEquals("Last key should now be 3", Integer.valueOf(3), keySet.last());

        // --------------------------------------------------------------------
        // Verify that the key set is still navigable (e.g., lower/ceiling operations).
        // --------------------------------------------------------------------
        assertEquals("lower(3) should be 2", Integer.valueOf(2), keySet.lower(3));
        assertEquals("ceiling(2) should be 2", Integer.valueOf(2), keySet.ceiling(2));
    }
}
