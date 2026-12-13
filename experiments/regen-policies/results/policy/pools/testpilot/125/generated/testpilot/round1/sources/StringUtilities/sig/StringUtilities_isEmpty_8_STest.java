package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.StringUtilities
// public static boolean isEmpty(CharSequence cs)
public class StringUtilities_isEmpty_8_STest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // Empty CharSequence implementations should be considered empty
        assertTrue(StringUtilities.isEmpty(""));
        assertTrue(StringUtilities.isEmpty(new StringBuilder()));

        // Non‑empty CharSequences should not be considered empty
        assertFalse(StringUtilities.isEmpty(" "));
        assertFalse(StringUtilities.isEmpty("abc"));
        assertFalse(StringUtilities.isEmpty(new StringBuilder("x")));
    }
}
