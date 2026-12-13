package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SBTest {

    @Test
    public void testRegionMatches() {
        // 1. Simple match with String inputs, case‑sensitive
        assertTrue(StringUtilities.regionMatches(
                "HelloWorld", false, 0,
                "Hello", 0, 5));

        // 2. Same strings but different case, case‑sensitive -> should fail
        assertFalse(StringUtilities.regionMatches(
                "HelloWorld", false, 0,
                "hello", 0, 5));

        // 3. Same strings different case, case‑insensitive -> should succeed
        assertTrue(StringUtilities.regionMatches(
                "HelloWorld", true, 0,
                "hello", 0, 5));

        // 4. Use a non‑String CharSequence (StringBuilder) as the source
        StringBuilder sb = new StringBuilder("AlphaBetaGamma");
        assertTrue(StringUtilities.regionMatches(
                sb, false, 5,
                "Beta", 0, 4));

        // 5. Invalid parameters: negative start index -> false
        assertFalse(StringUtilities.regionMatches(
                "abcde", false, -1,
                "ab", 0, 2));

        // 6. Invalid parameters: length larger than available region -> false
        assertFalse(StringUtilities.regionMatches(
                "short", false, 1,
                "longer", 0, 10));

        // 7. Null source CharSequence should cause a NullPointerException
        try {
            StringUtilities.regionMatches(null, false, 0, "test", 0, 4);
            fail("Expected NullPointerException for null cs");
        } catch (NullPointerException | IllegalArgumentException e) {
            // expected – the exact exception type depends on Convention.throwIfNull implementation
        }

        // 8. Null substring CharSequence should cause a NullPointerException
        try {
            StringUtilities.regionMatches("test", false, 0, null, 0, 4);
            fail("Expected NullPointerException for null substring");
        } catch (NullPointerException | IllegalArgumentException e) {
            // expected
        }
    }
}
