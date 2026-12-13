package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Tests the {@link CompactSet#clear()} method.
 */
public class CompactSet_clear_7_STest {

    @Test
    public void testClear() {
        // Arrange: create a set and populate it with a few elements
        CompactSet<Integer> set = new CompactSet<>();
        assertTrue(set.isEmpty());

        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));

        // Act: clear the set
        set.clear();

        // Assert: the set should be empty and report size 0
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());

        // No element should be reported as contained
        assertFalse(set.contains(1));
        assertFalse(set.contains(2));
        assertFalse(set.contains(3));

        // The iterator should have no elements
        Iterator<Integer> it = set.iterator();
        assertFalse(it.hasNext());

        // Adding new elements after clear should work normally
        set.add(42);
        assertEquals(1, set.size());
        assertTrue(set.contains(42));
        assertFalse(set.isEmpty());
    }
}
