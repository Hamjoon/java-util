package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class CompactSet_add_4_STest {

    @Test
    public void testAdd() {
        CompactSet<String> set = new CompactSet<>();

        // The set should start empty.
        assertTrue("Set should be empty initially", set.isEmpty());

        // Adding a new element must return true and increase the size.
        assertTrue("First addition of 'foo' should return true", set.add("foo"));
        assertEquals("Size should be 1 after adding 'foo'", 1, set.size());
        assertTrue("Set should contain 'foo'", set.contains("foo"));

        // Adding the same element again must return false and not change the size.
        assertFalse("Adding duplicate 'foo' should return false", set.add("foo"));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());

        // Adding a different element must succeed.
        assertTrue("Adding 'bar' should return true", set.add("bar"));
        assertEquals("Size should be 2 after adding 'bar'", 2, set.size());
        assertTrue("Set should contain both 'foo' and 'bar'",
                set.containsAll(Arrays.asList("foo", "bar")));

        // Verify behavior when adding null (implementation‑dependent).
        try {
            boolean nullAdded = set.add(null);
            // If null is allowed, the first addition returns true.
            assertTrue("Adding null for the first time should return true", nullAdded);
            assertTrue("Set should now contain null", set.contains(null));
            assertEquals("Size should reflect the added null element", 3, set.size());
        } catch (NullPointerException e) {
            // If null is not allowed, the size must stay unchanged.
            assertEquals("Size should remain 2 when null is rejected", 2, set.size());
        }
    }
}
