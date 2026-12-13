package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_regionMatches_5_SDTest {

    @Test
    public void testRegionMatches() {
        // Simple case‑sensitive match
        CharSequence cs1 = "HelloWorld";
        CharSequence sub1 = "World";
        assertTrue("Exact case‑sensitive region should match",
                StringUtilities.regionMatches(cs1, false, 5, sub1, 0, 5));

        // Case‑sensitive mismatch
        CharSequence sub1DiffCase = "world";
        assertFalse("Case‑sensitive region should not match when case differs",
                StringUtilities.regionMatches(cs1, false, 5, sub1DiffCase, 0, 5));

        // Case‑insensitive match
        assertTrue("Case‑insensitive region should match despite case differences",
                StringUtilities.regionMatches(cs1, true, 5, sub1DiffCase, 0, 5));

        // Matching a region that does not start at 0 in the substring
        CharSequence cs2 = "abcXYZdef";
        CharSequence sub2 = "123XYZ456";
        // compare "XYZ" from cs2 (index 3) with "XYZ" from sub2 (index 3)
        assertTrue("Region should match when both start indices are non‑zero",
                StringUtilities.regionMatches(cs2, false, 3, sub2, 3, 3));

        // Length zero should always return true (nothing to compare)
        assertTrue("Zero‑length region should always match",
                StringUtilities.regionMatches(cs2, false, 2, sub2, 4, 0));

        // Mismatched length (region longer than available) should return false
        // Here we ask to compare 4 characters but only 3 match
        assertFalse("Region should not match when length exceeds matching characters",
                StringUtilities.regionMatches(cs2, false, 3, sub2, 3, 4));

        // Verify that the method works with other CharSequence implementations
        CharSequence cs3 = new StringBuilder("MockitoTest");
        CharSequence sub3 = new StringBuffer("itoTe");
        // compare "itoTe" starting at index 4 in cs3 with sub3 starting at 0
        assertTrue("Method should work with StringBuilder and StringBuffer",
                StringUtilities.regionMatches(cs3, false, 4, sub3, 0, 5));
    }
}
