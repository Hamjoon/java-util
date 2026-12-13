package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringUtilities_commaSeparatedStringToSet_35_SUTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // 1. Simple comma‑separated values
        Set<String> simple = StringUtilities.commaSeparatedStringToSet("a,b,c");
        assertThat(simple, containsInAnyOrder("a", "b", "c"));
        assertEquals(3, simple.size());

        // 2. Values with surrounding whitespace – they should be trimmed
        Set<String> trimmed = StringUtilities.commaSeparatedStringToSet("  a ,  b ,c  ");
        assertThat(trimmed, containsInAnyOrder("a", "b", "c"));
        assertEquals(3, trimmed.size());

        // 3. Empty tokens and tokens that are only whitespace are ignored
        Set<String> ignoreEmpty = StringUtilities.commaSeparatedStringToSet("a,,b, ,c");
        assertThat(ignoreEmpty, containsInAnyOrder("a", "b", "c"));
        assertEquals(3, ignoreEmpty.size());

        // 4. Duplicate entries – the result is a Set, so duplicates disappear
        Set<String> duplicates = StringUtilities.commaSeparatedStringToSet("a,b,a");
        assertThat(duplicates, containsInAnyOrder("a", "b"));
        assertEquals(2, duplicates.size());

        // 5. Empty string returns an empty set (not null)
        Set<String> empty = StringUtilities.commaSeparatedStringToSet("");
        assertNotNull(empty);
        assertTrue(empty.isEmpty());

        // 6. Null input also returns an empty set (defensive programming)
        Set<String> nullInput = StringUtilities.commaSeparatedStringToSet(null);
        assertNotNull(nullInput);
        assertTrue(nullInput.isEmpty());
    }
}
