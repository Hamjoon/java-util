package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveSet_contains_5_STest {

    @Test
    public void testContains() {
        // Arrange: create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");

        // Act & Assert: verify that look‑ups are case‑insensitive
        assertTrue("Set should contain 'hello' (lower‑case)", set.contains("hello"));
        assertTrue("Set should contain 'HELLO' (upper‑case)", set.contains("HELLO"));
        assertTrue("Set should contain 'HeLLo' (mixed case)", set.contains("HeLLo"));

        assertTrue("Set should contain 'world' (lower‑case)", set.contains("world"));
        assertTrue("Set should contain 'WORLD' (upper‑case)", set.contains("WORLD"));
        assertTrue("Set should contain 'WoRlD' (mixed case)", set.contains("WoRlD"));

        // Negative cases: different string, null, and non‑String object
        assertFalse("Set should not contain 'foo'", set.contains("foo"));
        assertFalse("Set should not contain null", set.contains(null));
        assertFalse("Set should not contain an Integer", set.contains(123));
    }
}
