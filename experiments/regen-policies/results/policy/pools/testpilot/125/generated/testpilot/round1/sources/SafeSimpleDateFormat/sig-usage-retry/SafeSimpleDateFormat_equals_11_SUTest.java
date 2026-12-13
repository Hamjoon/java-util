package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SafeSimpleDateFormat#equals(Object)}.
 */
public class SafeSimpleDateFormat_equals_11_SUTest {

    @Test
    public void testEquals() {
        // same pattern, default locale & timezone -> should be equal
        SafeSimpleDateFormat fmt1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat fmt2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertTrue("Instances with identical pattern should be equal", fmt1.equals(fmt2));
        assertTrue("Symmetric equality failed", fmt2.equals(fmt1));

        // same instance -> true
        assertTrue("Object must be equal to itself", fmt1.equals(fmt1));

        // different pattern -> not equal
        SafeSimpleDateFormat fmtDiffPattern = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertFalse("Different pattern should not be equal", fmt1.equals(fmtDiffPattern));

        // compare with null and unrelated type -> false
        assertFalse("Should not be equal to null", fmt1.equals(null));
        assertFalse("Should not be equal to an unrelated type", fmt1.equals("some string"));
    }
}
