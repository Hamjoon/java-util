package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringUtilities_trimToNull_33_SBTest {

    @Test
    public void testTrimToNull() {
        // null input should stay null
        assertThat(StringUtilities.trimToNull(null), nullValue());

        // empty string becomes null
        assertThat(StringUtilities.trimToNull(""), nullValue());

        // whitespace‑only string becomes null
        assertThat(StringUtilities.trimToNull("   \t\n  "), nullValue());

        // string with leading/trailing whitespace is trimmed
        assertThat(StringUtilities.trimToNull("  abc  "), equalTo("abc"));

        // string with internal whitespace is left untouched after trimming edges
        assertThat(StringUtilities.trimToNull("  a b c  "), equalTo("a b c"));
    }
}
