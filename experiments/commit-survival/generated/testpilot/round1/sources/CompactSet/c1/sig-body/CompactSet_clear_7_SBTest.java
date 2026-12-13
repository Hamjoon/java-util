package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;

/**
 * Tests for {@link CompactSet#clear()}.
 */
public class CompactSet_clear_7_SBTest {

    @Test
    public void testClear() {
        // Create a CompactSet and populate it with several distinct elements
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isEmpty());

        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Clear the set
        set.clear();

        // After clear the set must be empty
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals("Size should be 0 after clear()", 0, set.size());
        assertFalse("Set should not contain previously added element after clear()", set.contains("alpha"));
        assertFalse("Set should not contain previously added element after clear()", set.contains("beta"));
        assertFalse("Set should not contain previously added element after clear()", set.contains("gamma"));

        // The iterator should have no elements
        Iterator<String> it = set.iterator();
        assertFalse("Iterator should have no elements after clear()", it.hasNext());

        // Calling clear on an already empty set must not cause any exception and must keep it empty
        set.clear();
        assertTrue("Set should remain empty after second clear()", set.isEmpty());
        assertEquals("Size should remain 0 after second clear()", 0, set.size());

        // After clearing, the set should still accept new elements
        set.add("delta");
        assertEquals("Size should be 1 after adding new element post‑clear", 1, set.size());
        assertTrue("Set should contain newly added element after clear", set.contains("delta"));
    }
}
