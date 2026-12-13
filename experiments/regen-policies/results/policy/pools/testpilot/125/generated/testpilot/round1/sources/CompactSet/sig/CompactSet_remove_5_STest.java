package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_5_STest {

    @Test
    public void testRemove() {
        // Create a CompactSet and populate it with a few values, including null
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add(null));

        // Verify initial size
        assertEquals(3, set.size());

        // Remove an element that exists – should return true and the element should disappear
        assertTrue(set.remove("a"));
        assertFalse(set.contains("a"));
        assertEquals(2, set.size());

        // Attempt to remove an element that does not exist – should return false and leave the set unchanged
        assertFalse(set.remove("c"));
        assertEquals(2, set.size());

        // Remove the null element – should return true and null should no longer be present
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(1, set.size());

        // Finally, remove the last remaining element and verify the set is empty
        assertTrue(set.remove("b"));
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }
}
