package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBUTest {

    @Test
    public void testWildcardToRegexString() {
        // Define test cases: input wildcard -> expected regex
        Object[][] cases = new Object[][]{
                // simple star
                {"*.txt", "^.*\\.txt$"},
                // question mark and literal dot
                {"file?.java", "^file.\\.java$"},
                // characters that need escaping
                {"data[0].csv", "^data\\[0\\]\\.csv$"},
                // backslash, star, question mark and dot
                {"backup\\*?.zip", "^backup\\\\.*.\\.zip$"},
                // empty string
                {"", "^$"},
                // combination of all special chars
                {"*?()[]$^.{|}\\", "^.*.\\(\\)\\[\\]\\$\\^\\.\\{\\|\\}\\\\$"}
        };

        for (Object[] c : cases) {
            String wildcard = (String) c[0];
            String expected = (String) c[1];
            String actual = StringUtilities.wildcardToRegexString(wildcard);
            assertEquals("Wildcard: \"" + wildcard + "\"", expected, actual);
        }
    }
}
