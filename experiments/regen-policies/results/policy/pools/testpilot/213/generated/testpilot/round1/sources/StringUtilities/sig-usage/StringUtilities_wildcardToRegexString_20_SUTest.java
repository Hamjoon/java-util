package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Tests for {@link StringUtilities#wildcardToRegexString(String)}.
 */
public class StringUtilities_wildcardToRegexString_20_SUTest {

    @Test
    public void testWildcardToRegexString() {
        // --------------------------------------------------------------------
        // Verify conversion of various wildcard patterns to the expected regex.
        // --------------------------------------------------------------------
        Map<String, String> cases = new LinkedHashMap<>();
        cases.put("", "^$");                     // empty pattern
        cases.put("*", "^.*$");                  // only *
        cases.put("?", "^.$");                   // only ?
        cases.put("*.txt", "^.*\\.txt$");        // simple extension wildcard
        cases.put("file?.txt", "^file.\\.txt$"); // ? replaces a single char
        cases.put("a*b?c", "^a.*b.c$");          // mixed * and ?
        cases.put("data[0].csv", "^data\\[0\\]\\.csv$"); // escape regex meta chars

        for (Map.Entry<String, String> e : cases.entrySet()) {
            String wildcard = e.getKey();
            String expectedRegex = e.getValue();
            String actualRegex = StringUtilities.wildcardToRegexString(wildcard);
            assertEquals("Wildcard \"" + wildcard + "\" should convert to regex",
                         expectedRegex, actualRegex);
        }

        // ---------------------------------------------------------------
        // Verify that the produced regex actually matches (or does not match)
        // strings as the original wildcard would dictate.
        // ---------------------------------------------------------------
        String txtRegex = StringUtilities.wildcardToRegexString("*.txt");
        assertTrue("notes.txt should match *.txt", Pattern.matches(txtRegex, "notes.txt"));
        assertFalse("notes.tx should NOT match *.txt", Pattern.matches(txtRegex, "notes.tx"));
        assertTrue("a.txt matches *.txt", Pattern.matches(txtRegex, "a.txt"));
        assertFalse("a.tx does not match *.txt", Pattern.matches(txtRegex, "a.tx"));

        // ---------------------------------------------------------------
        // Null handling – the implementation is expected to throw NPE.
        // ---------------------------------------------------------------
        try {
            StringUtilities.wildcardToRegexString(null);
            fail("Expected NullPointerException when wildcard is null");
        } catch (NullPointerException ignored) {
            // Expected behaviour
        }
    }
}
