package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class StringUtilities_commaSeparatedStringToSet_36_SDUTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // 1. Normal CSV with spaces, duplicates and empty entries
        String csv = "apple, banana ,apple,  , cherry ,  ";
        Set<String> expected = new HashSet<>(Arrays.asList("apple", "banana", "cherry"));
        Set<String> actual = StringUtilities.commaSeparatedStringToSet(csv);
        assertEquals("The set should contain trimmed, unique, non‑empty values", expected, actual);

        // 2. Empty string should yield an empty set
        assertTrue("Empty string must produce an empty set",
                StringUtilities.commaSeparatedStringToSet("").isEmpty());

        // 3. Null input should also yield an empty set
        assertTrue("Null input must produce an empty set",
                StringUtilities.commaSeparatedStringToSet(null).isEmpty());

        // 4. String with only commas and whitespace should produce an empty set
        assertTrue("String with only commas/whitespace must produce an empty set",
                StringUtilities.commaSeparatedStringToSet(" , ,  , ").isEmpty());

        // 5. Verify that the returned set is not order‑dependent (i.e., any Set implementation)
        //    by checking that it contains exactly the expected elements regardless of order.
        assertThat("Result set should contain exactly the expected elements",
                actual, Matchers.containsInAnyOrder("apple", "banana", "cherry"));
    }
}
