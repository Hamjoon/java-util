package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringUtilities_isEmpty_8_SBTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty (delegates to isWhitespace)
        assertThat(StringUtilities.isEmpty(null), is(true));

        // Empty CharSequence
        assertThat(StringUtilities.isEmpty(""), is(true));

        // Only whitespace characters
        assertThat(StringUtilities.isEmpty("   "), is(true));
        assertThat(StringUtilities.isEmpty("\t\n\r"), is(true));

        // Mixed whitespace and non‑whitespace – should be false
        assertThat(StringUtilities.isEmpty(" a "), is(false));
        assertThat(StringUtilities.isEmpty("text"), is(false));

        // CharSequence implementation other than String
        CharSequence sb = new StringBuilder("   ");
        assertThat(StringUtilities.isEmpty(sb), is(true));

        CharSequence sb2 = new StringBuilder("x");
        assertThat(StringUtilities.isEmpty(sb2), is(false));
    }
}
