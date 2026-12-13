package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isEmpty_9_SUTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null string should be empty", StringUtilities.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // strings containing any character (including whitespace) are not empty
        assertFalse("space string should not be empty", StringUtilities.isEmpty(" "));
        assertFalse("newline string should not be empty", StringUtilities.isEmpty("\n"));
        assertFalse("single character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("multiple characters should not be empty", StringUtilities.isEmpty("test"));
        assertFalse("unicode character should not be empty", StringUtilities.isEmpty("\u2603"));
    }
}
