package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#regionMatches(CharSequence, boolean, int, CharSequence, int, int)}.
 */
public class StringUtilities_regionMatches_5_SDTest {

    @Test
    public void testRegionMatches() {
        // Simple exact match, case‑sensitive
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0,
                "HelloWorld", 0, 10));
        // Partial match, case‑sensitive
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 5,
                "World", 0, 5));
        // Case‑insensitive match
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0,
                "helloworld", 0, 10));
        // Same characters but different case – should fail when ignoreCase = false
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 0,
                "helloworld", 0, 10));

        // Mismatched length – region is shorter than requested length
        assertFalse(StringUtilities.regionMatches("Hello", false, 0,
                "HelloWorld", 0, 10));

        // Using a different CharSequence implementation (StringBuilder)
        StringBuilder sb = new StringBuilder("AbCdEfGh");
        assertTrue(StringUtilities.regionMatches(sb, true, 2,
                "cdef", 0, 4));

        // Verify that out‑of‑range indices throw the expected exception.
        // The contract of regionMatches in StringUtilities mirrors that of
        // java.lang.String.regionMatches, which throws IndexOutOfBoundsException
        // for illegal start positions or lengths.
        try {
            StringUtilities.regionMatches("abc", false, -1, "abc", 0, 1);
            fail("Expected IndexOutOfBoundsException for negative thisStart");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            StringUtilities.regionMatches("abc", false, 0, "abc", -1, 1);
            fail("Expected IndexOutOfBoundsException for negative start");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            StringUtilities.regionMatches("abc", false, 2, "abc", 0, 2);
            fail("Expected IndexOutOfBoundsException for length exceeding source");
        } catch (IndexOutOfBoundsException ignored) { }

        // Null arguments should result in NullPointerException
        try {
            StringUtilities.regionMatches(null, false, 0, "test", 0, 1);
            fail("Expected NullPointerException for null cs");
        } catch (NullPointerException ignored) { }

        try {
            StringUtilities.regionMatches("test", false, 0, null, 0, 1);
            fail("Expected NullPointerException for null substring");
        } catch (NullPointerException ignored) { }
    }
}
