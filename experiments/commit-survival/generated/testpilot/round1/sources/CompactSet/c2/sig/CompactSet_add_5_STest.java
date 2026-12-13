package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_add_5_STest {

    @Test
    public void testAdd() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Adding a new element should succeed and increase the size
        assertTrue("First add should return true", set.add("first"));
        assertEquals("Size should be 1 after first add", 1, set.size());
        assertTrue("Set should contain the added element", set.contains("first"));

        // Adding a different element should also succeed
        assertTrue("Second distinct add should return true", set.add("second"));
        assertEquals("Size should be 2 after adding a second distinct element", 2, set.size());
        assertTrue("Set should contain the second element", set.contains("second"));

        // Adding a duplicate element should return false and not change the size
        assertFalse("Adding a duplicate should return false", set.add("first"));
        assertEquals("Size should remain 2 after duplicate add", 2, set.size());

        // Adding null (if supported) – CompactSet permits null values, so it should behave like any other element
        assertTrue("Adding null should return true the first time", set.add(null));
        assertEquals("Size should be 3 after adding null", 3, set.size());
        assertTrue("Set should contain null after addition", set.contains(null));

        // Adding null again should be considered a duplicate
        assertFalse("Adding null a second time should return false", set.add(null));
        assertEquals("Size should remain 3 after duplicate null add", 3, set.size());
    }
}
