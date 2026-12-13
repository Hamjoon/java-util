package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SBDUTest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive set and add a couple of strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("World"));
        assertEquals(2, set.size());

        // Act & Assert: remove using a different case – should succeed
        assertTrue(set.remove("hello"));
        assertFalse(set.contains("Hello"));
        assertEquals(1, set.size());

        // Removing the same logical element again should return false
        assertFalse(set.remove("HELLO"));

        // Removing a string that was never added should return false
        assertFalse(set.remove("foo"));

        // Removing an object of a different type should also return false
        assertFalse(set.remove(123));

        // The remaining element should still be present
        assertTrue(set.contains("World"));
        assertEquals(1, set.size());
    }
}
