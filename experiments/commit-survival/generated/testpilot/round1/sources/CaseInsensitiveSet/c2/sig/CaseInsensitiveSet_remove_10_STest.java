package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_STest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("World"));
        assertTrue(set.add("TeSt"));

        // Remove using a different case – should succeed and be case‑insensitive
        assertTrue(set.remove("hello"));
        assertFalse(set.contains("Hello"));
        assertFalse(set.contains("hello"));

        // Attempt to remove a value that is not present – should return false
        assertFalse(set.remove("nonexistent"));

        // Remove another element using a different case
        assertTrue(set.remove("WORLD"));
        assertFalse(set.contains("world"));
        assertFalse(set.contains("World"));

        // Removing null should safely return false (no NPE)
        assertFalse(set.remove(null));

        // Verify the remaining contents of the set
        assertEquals(1, set.size());
        assertTrue(set.contains("test")); // original "TeSt" should still be present

        // Finally, remove the last element and confirm the set is empty
        assertTrue(set.remove("TEST"));
        assertTrue(set.isEmpty());
    }
}
