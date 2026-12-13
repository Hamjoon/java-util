package com.cedarsoftware.util;

// com.cedarsoftware.util.ConcurrentNavigableSetNullSafe
// public boolean add(E e)
import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#add(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_add_22_STest {

    @Test
    public void testAdd() {
        // Arrange: create a null‑safe wrapper around a real concurrent set
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Act & Assert: adding a new element should succeed and return true
        assertTrue("First insertion of \"alpha\" must return true", set.add("alpha"));
        // Adding the same element again must return false (no change)
        assertFalse("Second insertion of the same element must return false", set.add("alpha"));

        // Verify the internal state of the set
        assertEquals("Set should contain exactly one non‑null element", 1, set.size());
        assertTrue("Set must contain the element that was added", set.contains("alpha"));
        assertFalse("Set must not contain null", set.contains(null));
    }

    /**
     * The {@code add} method is expected to be null‑safe, i.e. it should not accept {@code null}
     * values. The implementation throws a {@link NullPointerException} when {@code null} is
     * supplied, which is the contract of the underlying {@link java.util.concurrent.ConcurrentSkipListSet}.
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullThrows() {
        // Arrange
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Act: this should throw NullPointerException
        set.add(null);
    }
}
