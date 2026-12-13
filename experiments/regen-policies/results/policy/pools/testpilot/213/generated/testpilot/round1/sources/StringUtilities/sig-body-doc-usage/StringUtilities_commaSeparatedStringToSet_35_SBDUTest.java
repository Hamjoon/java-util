package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Set;

public class StringUtilities_commaSeparatedStringToSet_35_SBDUTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // 1. Null input should yield an empty set
        Set<String> result = StringUtilities.commaSeparatedStringToSet(null);
        assertTrue("Result should be empty for null input", result.isEmpty());

        // 2. Empty string and whitespace‑only string should also yield an empty set
        assertTrue(StringUtilities.commaSeparatedStringToSet("").isEmpty());
        assertTrue(StringUtilities.commaSeparatedStringToSet("   ").isEmpty());

        // 3. Simple comma‑separated values – verify trimming and uniqueness
        result = StringUtilities.commaSeparatedStringToSet("apple, banana, cherry, apple,  ");
        assertEquals("Set should contain three unique elements", 3, result.size());
        assertThat(result, Matchers.containsInAnyOrder("apple", "banana", "cherry"));

        // 4. Input with consecutive commas and blank entries – they must be ignored
        result = StringUtilities.commaSeparatedStringToSet("a,,b, ,c");
        assertEquals("Set should contain three elements, ignoring empty entries", 3, result.size());
        assertThat(result, Matchers.containsInAnyOrder("a", "b", "c"));

        // 5. Input with leading/trailing whitespace around each token
        result = StringUtilities.commaSeparatedStringToSet("  foo  ,  bar ,baz  ");
        assertEquals("Set should contain three trimmed elements", 3, result.size());
        assertThat(result, Matchers.containsInAnyOrder("foo", "bar", "baz"));
    }
}
