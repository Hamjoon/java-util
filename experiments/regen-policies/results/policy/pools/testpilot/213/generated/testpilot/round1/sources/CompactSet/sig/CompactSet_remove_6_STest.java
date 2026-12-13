package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CompactSet_remove_6_STest {

    @Test
    public void testRemove() {
        // Create a CompactSet and populate it with a few values, including null
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add(null));

        // Verify initial size
        assertEquals(3, set.size());

        // Remove an existing element and verify the result
        assertTrue("Existing element should be removed", set.remove("alpha"));
        assertFalse("Removed element should no longer be present", set.contains("alpha"));
        assertEquals("Size should decrement after removal", 2, set.size());

        // Remove a null element and verify the result
        assertTrue("Null element should be removable", set.remove(null));
        assertFalse("Null should no longer be present", set.contains(null));
        assertEquals("Size should decrement after null removal", 1, set.size());

        // Attempt to remove a non‑existent element and verify the result
        assertFalse("Removing a non‑existent element should return false", set.remove("gamma"));
        assertEquals("Size should remain unchanged after failed removal", 1, set.size());
    }
}
