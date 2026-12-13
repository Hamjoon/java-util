package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBDUTest {

    @Test
    public void testWildcardToRegexString() {
        // Prepare a set of wildcard inputs and the expected regex outputs.
        java.util.Map<String, String> cases = new java.util.LinkedHashMap<>();
        cases.put("", "^$");                                 // empty string
        cases.put("*", "^.*$");                              // only *
        cases.put("?", "^.$");                               // only ?
        cases.put("*.txt", "^.*\\.txt$");                    // simple * with escaped .
        cases.put("file?.txt", "^file.\\.txt$");             // ? and escaped .
        cases.put("a(b)c", "^a\\(b\\)c$");                   // escaped parentheses
        cases.put("[test]*", "^\\[test\\].*$");              // escaped [ and ]
        cases.put("data[0].*", "^data\\[0\\]\\.\\*$");       // escaped [ ] . and *
        cases.put("?.*", "^.\\..*$");                        // combination of ? and *
        // many escaped chars: parentheses, wildcard ?, literal dot, and braces
        cases.put("file(name)?.{ext}", "^file\\(name\\).\\.{ext\\}$");

        for (java.util.Map.Entry<String, String> entry : cases.entrySet()) {
            String wildcard = entry.getKey();
            String expected = entry.getValue();
            String actual = StringUtilities.wildcardToRegexString(wildcard);
            assertEquals("Wildcard: \"" + wildcard + "\"", expected, actual);
        }
    }
}
