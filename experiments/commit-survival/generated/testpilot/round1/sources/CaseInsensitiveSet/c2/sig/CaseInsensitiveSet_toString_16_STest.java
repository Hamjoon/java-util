package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class CaseInsensitiveSet_toString_16_STest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CaseInsensitiveSet empty = new CaseInsensitiveSet();
        assertEquals("[]", empty.toString());

        // Populate the set with case‑insensitive values
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // duplicate, different case – should not create a new entry

        String result = set.toString();

        // Strip the surrounding brackets and whitespace, then split on commas
        String trimmed = result.replaceAll("[\\[\\]\\s]", "");
        String[] elements = trimmed.isEmpty() ? new String[0] : trimmed.split(",");

        // The set should contain exactly two elements
        assertEquals(2, elements.length);

        // Verify that the elements are the original case versions that were first added
        assertThat(Arrays.asList(elements), Matchers.containsInAnyOrder("Hello", "world"));
    }
}
