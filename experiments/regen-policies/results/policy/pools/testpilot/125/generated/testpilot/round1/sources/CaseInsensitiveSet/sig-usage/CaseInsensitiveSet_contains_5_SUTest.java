package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_contains_5_SUTest {

    @Test
    public void testContains() {
        // Arrange: create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add(null);

        // Act & Assert: verify that look‑ups are case‑insensitive
        assertTrue("Should contain 'hello' (different case)", set.contains("hello"));
        assertTrue("Should contain 'HELLO' (different case)", set.contains("HELLO"));
        assertTrue("Should contain 'World' (exact case)", set.contains("World"));
        assertTrue("Should contain 'world' (different case)", set.contains("world"));

        // Act & Assert: verify that null is handled correctly
        assertTrue("Should contain null after it was added", set.contains(null));

        // Act & Assert: verify that non‑present values are reported as absent
        assertFalse("Should not contain 'foo'", set.contains("foo"));
        assertFalse("Should not contain an unrelated object type", set.contains(123));
    }
}
