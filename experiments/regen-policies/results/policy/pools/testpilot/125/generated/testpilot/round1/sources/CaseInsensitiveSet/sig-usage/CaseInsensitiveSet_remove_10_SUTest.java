package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_remove_10_SUTest {

    @Test
    public void testRemove() {
        // Arrange: create a case‑insensitive set and add a mixed‑case element
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("HeLLo");

        // Pre‑condition: the set should contain the element regardless of case
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'HELLO' (case‑insensitive)", set.contains("HELLO"));

        // Act: remove the element using a different case
        boolean removed = set.remove("hELLo");

        // Assert: remove should report true and the element must no longer be present
        assertTrue("remove should return true for an existing element", removed);
        assertFalse("Set should no longer contain 'hello' after removal", set.contains("hello"));
        assertFalse("Set should no longer contain 'HELLO' after removal", set.contains("HELLO"));

        // Act & Assert: attempting to remove a non‑existent element should return false
        assertFalse("remove should return false when element is absent", set.remove("world"));
    }
}
