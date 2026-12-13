package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_STest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive set and add elements with mixed case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add("TeSt");

        // Pre‑condition checks
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive)", set.contains("WORLD"));
        assertTrue("Set should contain 'test' (case‑insensitive)", set.contains("test"));
        assertEquals("Set size should be 3", 3, set.size());

        // Act: remove an element using a different case
        boolean removedHello = set.remove("HELLO");
        boolean removedWorld = set.remove("world");
        boolean removedMissing = set.remove("missing"); // element not present

        // Assert: removal results
        assertTrue("remove('HELLO') should return true", removedHello);
        assertTrue("remove('world') should return true", removedWorld);
        assertFalse("remove('missing') should return false", removedMissing);

        // Assert: set no longer contains the removed elements (any case)
        assertFalse("Set should no longer contain 'hello'", set.contains("hello"));
        assertFalse("Set should no longer contain 'WORLD'", set.contains("WORLD"));
        // The remaining element should still be present
        assertTrue("Set should still contain 'test'", set.contains("TeSt"));
        assertEquals("Set size should be 1 after removals", 1, set.size());
    }
}
