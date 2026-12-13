package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#remove(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_remove_23_SBTest {

    @Test
    public void testRemove() {
        // Create a backing concurrent set and wrap it with the null‑safe wrapper.
        ConcurrentSkipListSet<String> backing = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with a regular element and a null element.
        assertTrue("Should be able to add a non‑null element", set.add("a"));
        assertTrue("Should be able to add a null element", set.add(null));

        // Remove an existing non‑null element.
        assertTrue("remove(\"a\") should return true when element is present", set.remove("a"));
        assertFalse("Set should no longer contain \"a\" after removal", set.contains("a"));

        // Attempt to remove the same non‑null element again.
        assertFalse("remove(\"a\") should return false when element is absent", set.remove("a"));

        // Remove the null element.
        assertTrue("remove(null) should return true when null is present", set.remove(null));
        assertFalse("Set should no longer contain null after removal", set.contains(null));

        // Attempt to remove null again.
        assertFalse("remove(null) should return false when null is absent", set.remove(null));

        // Verify that removing an object of an incompatible type throws ClassCastException.
        try {
            set.remove(Integer.valueOf(1));
            fail("Expected ClassCastException when removing an element of the wrong type");
        } catch (ClassCastException expected) {
            // Expected path – the wrapper casts the argument to the generic type.
        }
    }
}
