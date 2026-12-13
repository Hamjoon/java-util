package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_add_9_SDTest {

    @Test
    public void testAdd() {
        // Create a fresh CaseInsensitiveSet for Strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should return true and increase the size
        boolean firstAddResult = set.add("Hello");
        assertTrue("First addition of \"Hello\" should return true", firstAddResult);
        assertEquals("Set size should be 1 after first addition", 1, set.size());

        // Adding the same element with different case should be considered duplicate
        boolean secondAddResult = set.add("hello");
        assertFalse("Adding \"hello\" (different case) should return false", secondAddResult);
        assertEquals("Set size should remain 1 after duplicate addition", 1, set.size());

        // The set should contain the element regardless of case
        assertTrue("Set should contain \"HELLO\" (case‑insensitive lookup)", set.contains("HELLO"));
        assertTrue("Set should contain \"HeLLo\" (case‑insensitive lookup)", set.contains("HeLLo"));

        // Adding a completely different string should succeed
        boolean thirdAddResult = set.add("World");
        assertTrue("Adding a distinct element \"World\" should return true", thirdAddResult);
        assertEquals("Set size should be 2 after adding a distinct element", 2, set.size());

        // Verify both elements are present (case‑insensitively)
        assertThat(set, Matchers.containsInAnyOrder("Hello", "World"));
    }
}
