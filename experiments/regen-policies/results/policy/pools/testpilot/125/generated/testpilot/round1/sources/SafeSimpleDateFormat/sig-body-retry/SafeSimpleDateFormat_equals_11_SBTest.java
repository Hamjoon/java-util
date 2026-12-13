package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link SafeSimpleDateFormat#equals(Object)}.
 *
 * The current implementation of {@code SafeSimpleDateFormat} does not override {@code Object.equals},
 * therefore equality is based on reference identity. This test verifies that behaviour.
 */
public class SafeSimpleDateFormat_equals_11_SBTest {

    @Test
    public void testEqualsReferenceIdentity() {
        // Two distinct SafeSimpleDateFormat instances with the same pattern are NOT equal
        SafeSimpleDateFormat ssd1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat ssd2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertFalse("Two distinct SafeSimpleDateFormat objects with the same pattern must NOT be equal",
                ssd1.equals(ssd2));

        // A SafeSimpleDateFormat is NOT equal to a plain SimpleDateFormat even if the pattern matches
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        assertFalse("SafeSimpleDateFormat must NOT be equal to SimpleDateFormat with the same pattern",
                ssd1.equals(sdf));

        // Different pattern – also not equal (as expected)
        SafeSimpleDateFormat ssdDiff = new SafeSimpleDateFormat("MM/dd/yyyy");
        assertFalse("SafeSimpleDateFormat with a different pattern must NOT be equal",
                ssd1.equals(ssdDiff));

        // Null – must return false
        assertFalse("SafeSimpleDateFormat must not be equal to null", ssd1.equals(null));

        // Same reference – must be equal
        assertTrue("SafeSimpleDateFormat must be equal to itself", ssd1.equals(ssd1));
    }
}
