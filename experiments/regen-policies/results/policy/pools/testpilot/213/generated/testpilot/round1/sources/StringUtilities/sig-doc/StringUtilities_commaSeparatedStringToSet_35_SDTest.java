package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;

public class StringUtilities_commaSeparatedStringToSet_35_SDTest {

    @Test
    public void testCommaSeparatedStringToSet() {
        // Normal case with duplicates, extra spaces and trailing commas
        String csv = "apple, banana, cherry, apple,  ";
        Set<String> result = StringUtilities.commaSeparatedStringToSet(csv);
        assertEquals("Result should contain three unique trimmed values", 3, result.size());
        assertTrue("Result should contain 'apple'", result.contains("apple"));
        assertTrue("Result should contain 'banana'", result.contains("banana"));
        assertTrue("Result should contain 'cherry'", result.contains("cherry"));

        // Null input should yield an empty set
        Set<String> nullResult = StringUtilities.commaSeparatedStringToSet(null);
        assertNotNull("Result for null input should not be null", nullResult);
        assertTrue("Result for null input should be empty", nullResult.isEmpty());

        // Input that becomes empty after trimming and filtering
        String emptyCsv = " , ,   ,\t";
        Set<String> emptyResult = StringUtilities.commaSeparatedStringToSet(emptyCsv);
        assertNotNull("Result for whitespace‑only input should not be null", emptyResult);
        assertTrue("Result for whitespace‑only input should be empty", emptyResult.isEmpty());

        // Verify that the set is case‑sensitive (i.e., "Apple" and "apple" are distinct)
        String caseCsv = "Apple, apple, APPLE";
        Set<String> caseResult = StringUtilities.commaSeparatedStringToSet(caseCsv);
        assertEquals("Case‑sensitive distinct entries should be three", 3, caseResult.size());
        assertTrue(caseResult.containsAll(Arrays.asList("Apple", "apple", "APPLE")));
    }
}
