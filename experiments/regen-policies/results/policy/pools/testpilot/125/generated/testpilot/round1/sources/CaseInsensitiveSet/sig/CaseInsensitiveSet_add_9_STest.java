package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_add_9_STest {

    @Test
    public void testAdd() {
        // Create a fresh case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Adding a new element should succeed and return true
        assertTrue("First add of \"Hello\" should return true", set.add("Hello"));
        assertEquals("Set size should be 1 after first add", 1, set.size());

        // Adding the same element with different case should be considered a duplicate
        assertFalse("Second add of \"hello\" (different case) should return false", set.add("hello"));
        assertEquals("Set size should remain 1 after duplicate add", 1, set.size());

        // The set should report containment regardless of case
        assertTrue("Set should contain \"HELLO\" (case‑insensitive)", set.contains("HELLO"));
        assertTrue("Set should contain \"HeLLo\" (case‑insensitive)", set.contains("HeLLo"));

        // Adding a distinct element should succeed
        assertTrue("Add of a different element \"World\" should return true", set.add("World"));
        assertEquals("Set size should be 2 after adding a distinct element", 2, set.size());

        // Verify both elements are present case‑insensitively
        assertThat(set, Matchers.containsInAnyOrder("Hello", "World"));

        // Null handling: first null add should succeed, second should be duplicate
        assertTrue("First add of null should return true", set.add(null));
        assertEquals("Set size should be 3 after adding null", 3, set.size());
        assertFalse("Second add of null should return false", set.add(null));
        assertEquals("Set size should remain 3 after duplicate null add", 3, set.size());

        // Null should be reported as contained
        assertTrue("Set should contain null", set.contains(null));
    }
}
