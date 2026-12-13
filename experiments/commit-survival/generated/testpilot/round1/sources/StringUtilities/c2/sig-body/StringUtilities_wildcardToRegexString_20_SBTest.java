package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBTest {

    @Test
    public void testWildcardToRegexString() {
        Object[][] cases = {
                // empty string
                {"", "^$"},
                // no wildcards, no special regex chars
                {"plain", "^plain$"},
                // simple star
                {"*", "^.*$"},
                // question mark and literal dot
                {"?.txt", "^.\\.txt$"},
                // mixed question mark and literal dot
                {"file?.txt", "^file.\\.txt$"},
                // character class brackets and star
                {"data[0-9]*.log", "^data\\[0-9\\].*\\.log$"},
                // parentheses need escaping
                {"a(b)c", "^a\\(b\\)c$"},
                // backslashes need escaping
                {"path\\to\\*file", "^path\\\\to\\\\.*file$"},
                // curly braces and pipe need escaping
                {"{foo}|bar", "^\\{foo\\}\\|bar$"}
        };

        for (Object[] testCase : cases) {
            String wildcard = (String) testCase[0];
            String expectedRegex = (String) testCase[1];
            String actualRegex = StringUtilities.wildcardToRegexString(wildcard);
            assertEquals("Wildcard pattern: \"" + wildcard + "\"", expectedRegex, actualRegex);
        }
    }
}
