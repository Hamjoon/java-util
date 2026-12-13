package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CaseInsensitiveSet#toString()} implementation.
 */
public class CaseInsensitiveSet_toString_16_SBTest {

    @Test
    public void testToString() {
        // Create a case‑insensitive set and add elements that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("ONE");   // duplicate in a case‑insensitive sense – should not create a new entry
        set.add("Two");
        set.add("three");
        set.add("THREE"); // another case‑insensitive duplicate

        // Verify the logical size of the set – duplicates must be ignored.
        assertEquals("Set should contain only three distinct elements", 3, set.size());

        // Obtain the string representation.
        String result = set.toString();

        // The representation should be a standard collection format, e.g. "[One, Two, three]"
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));

        // It must contain each distinct element exactly once (case as originally added).
        // Since the underlying map preserves the first inserted case, we expect "One", "Two", "three".
        assertThat(result, Matchers.containsString("One"));
        assertThat(result, Matchers.containsString("Two"));
        assertThat(result, Matchers.containsString("three"));

        // Ensure that the duplicate forms ("ONE", "THREE") are not present.
        assertThat(result, Matchers.not(Matchers.containsString("ONE")));
        assertThat(result, Matchers.not(Matchers.containsString("THREE")));

        // Finally, verify that the string representation matches the keySet's toString().
        // The CaseInsensitiveSet implementation delegates to map.keySet().toString().
        // We can obtain the same string via reflection on the internal map if needed,
        // but a simpler contract check is that the result parses back to a set of the same size.
        String trimmed = result.substring(1, result.length() - 1); // strip brackets
        String[] parts = trimmed.split(",\\s*");
        assertEquals("Parsed element count should equal set size", set.size(), parts.length);
    }
}
