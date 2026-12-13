package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_remove_23_STest {

    @Test
    public void testRemove() {
        // Create an underlying concurrent navigable set.
        ConcurrentSkipListSet<Integer> underlying = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(underlying);

        // Populate the set.
        assertTrue(set.add(1));
        assertTrue(set.add(2));
        assertTrue(set.add(3));

        // 1️⃣ Remove an element that exists – should return true and actually remove it.
        assertTrue("Removing an existing element must return true", set.remove(2));
        assertFalse("Element 2 should no longer be present after removal", set.contains(2));

        // 2️⃣ Attempt to remove an element that is not present – should return false.
        assertFalse("Removing a non‑existent element must return false", set.remove(4));

        // 3️⃣ Attempt to remove null – the implementation is null‑safe, so it must return false
        //    and must not throw a NullPointerException.
        assertFalse("Removing null must return false and not throw", set.remove(null));

        // Verify the final size reflects the successful removal only.
        assertEquals("Set size should be 2 after the above operations", 2, set.size());
    }
}
