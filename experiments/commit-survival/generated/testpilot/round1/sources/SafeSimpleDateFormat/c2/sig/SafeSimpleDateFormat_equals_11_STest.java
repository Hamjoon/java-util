package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_equals_11_STest {

    @Test
    public void testEquals() {
        // Instances with the same pattern should be equal
        SafeSimpleDateFormat fmt1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat fmt2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        // Instance with a different pattern should not be equal
        SafeSimpleDateFormat fmt3 = new SafeSimpleDateFormat("MM/dd/yyyy");

        // Reflexive
        assertTrue(fmt1.equals(fmt1));

        // Symmetric and consistent for same pattern
        assertTrue(fmt1.equals(fmt2));
        assertTrue(fmt2.equals(fmt1));

        // Different pattern -> not equal
        assertFalse(fmt1.equals(fmt3));

        // Comparison with null -> not equal
        assertFalse(fmt1.equals(null));

        // Comparison with an unrelated type -> not equal
        assertFalse(fmt1.equals("yyyy-MM-dd"));
    }
}
