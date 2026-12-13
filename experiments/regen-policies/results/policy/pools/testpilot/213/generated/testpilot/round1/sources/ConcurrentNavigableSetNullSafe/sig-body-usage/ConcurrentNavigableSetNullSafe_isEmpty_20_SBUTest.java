package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 */
public class ConcurrentNavigableSetNullSafe_isEmpty_20_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create an empty underlying NavigableSet
        ConcurrentSkipListSet<Integer> backingSet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Initially the set should be empty
        assertTrue("Set should be empty right after construction", set.isEmpty());

        // Add an element and verify the set is no longer empty
        assertTrue("Add operation should succeed", set.add(42));
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify emptiness again
        assertTrue("Remove operation should succeed", set.remove(42));
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Add multiple elements, clear the set and verify emptiness
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse("Set should not be empty after adding several elements", set.isEmpty());

        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
    }
}
