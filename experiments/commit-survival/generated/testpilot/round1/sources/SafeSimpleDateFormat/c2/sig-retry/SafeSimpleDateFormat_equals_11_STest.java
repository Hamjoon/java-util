package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_equals_11_STest {

    @Test
    public void testEquals() {
        // Instances with the same pattern are *not* considered equal by SafeSimpleDateFormat
        // because the class does not override Object.equals() to compare the pattern.
        SafeSimpleDateFormat fmt1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat fmt2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Instance with a different pattern
        SafeSimpleDateFormat fmt3 = new SafeSimpleDateFormat("MM/dd/yyyy");

        // Reflexive: an object must be equal to itself
        assertTrue(fmt1.equals(fmt1));

        // Symmetric & consistent: different instances are not equal, even if the pattern matches
        assertFalse(fmt1.equals(fmt2));
        assertFalse(fmt2.equals(fmt1));

        // Different pattern -> not equal (already covered by the above, but kept for clarity)
        assertFalse(fmt1.equals(fmt3));

        // Comparison with null -> not equal
        assertFalse(fmt1.equals(null));

        // Comparison with an unrelated type -> not equal
        assertFalse(fmt1.equals("yyyy-MM-dd"));
    }
}
