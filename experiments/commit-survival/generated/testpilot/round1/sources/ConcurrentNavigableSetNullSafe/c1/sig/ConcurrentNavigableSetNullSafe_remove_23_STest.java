package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import java.util.concurrent.ConcurrentSkipListSet;
import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_remove_23_STest {

    @Test
    public void testRemove() {
        // Underlying set that does NOT support nulls
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate with a regular element and a null element
        assertTrue("add(1) should succeed", set.add(1));
        assertTrue("add(null) should succeed", set.add(null));

        // Verify both elements are present
        assertTrue("set should contain 1", set.contains(1));
        assertTrue("set should contain null", set.contains(null));

        // Remove an existing non‑null element
        assertTrue("remove(1) should return true for existing element", set.remove(1));
        assertFalse("set should no longer contain 1 after removal", set.contains(1));

        // Remove an existing null element
        assertTrue("remove(null) should return true for existing null", set.remove(null));
        assertFalse("set should no longer contain null after removal", set.contains(null));

        // Attempt to remove a non‑existent element
        assertFalse("remove(2) should return false when element is absent", set.remove(2));
    }
}
