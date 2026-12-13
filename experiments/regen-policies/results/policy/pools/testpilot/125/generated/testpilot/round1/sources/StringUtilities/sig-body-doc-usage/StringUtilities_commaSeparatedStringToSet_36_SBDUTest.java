package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

public class StringUtilities_commaSeparatedStringToSet_36_SBDUTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // 1. Null input should yield an empty set
        Set<String> result = StringUtilities.commaSeparatedStringToSet(null);
        assertNotNull("Result should never be null", result);
        assertTrue("Null input must return an empty set", result.isEmpty());

        // 2. Empty or whitespace‑only input should also yield an empty set
        assertTrue(StringUtilities.commaSeparatedStringToSet("").isEmpty());
        assertTrue(StringUtilities.commaSeparatedStringToSet("   ").isEmpty());

        // 3. Normal CSV with spaces and duplicate entries
        String csv = " apple, banana ,  cherry,apple,  ,  ,  banana  ";
        Set<String> expected = new HashSet<>();
        expected.add("apple");
        expected.add("banana");
        expected.add("cherry");

        result = StringUtilities.commaSeparatedStringToSet(csv);
        assertEquals("Set should contain exactly the unique, trimmed, non‑empty tokens", expected, result);
        assertEquals("Set size should be 3", 3, result.size());

        // 4. Single element without commas
        result = StringUtilities.commaSeparatedStringToSet("single");
        assertEquals("Single element should be returned as a set of size 1", 1, result.size());
        assertTrue("Set should contain the single element", result.contains("single"));

        // 5. Elements that are only whitespace after trimming are ignored
        result = StringUtilities.commaSeparatedStringToSet(" , ,   ,value,   ");
        assertEquals("Only non‑empty trimmed token should remain", 1, result.size());
        assertTrue("Set should contain the non‑empty token", result.contains("value"));
    }
}
