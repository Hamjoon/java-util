package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_equals_11_SUTest {

    @Test
    public void testEquals() {
        // Two distinct instances, even with the same pattern, are NOT equal
        // because SafeSimpleDateFormat does not override Object.equals().
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertFalse("Distinct instances with identical pattern must NOT be equal", sdf1.equals(sdf2));
        assertFalse("Equality must be symmetric for distinct instances", sdf2.equals(sdf1));

        // An instance must be equal to itself (reflexivity)
        assertTrue("Instance must be equal to itself", sdf1.equals(sdf1));

        // Different pattern -> also not equal (already covered by the first check,
        // but we keep it for clarity)
        SafeSimpleDateFormat sdf3 = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertFalse("Instances with different patterns must not be equal", sdf1.equals(sdf3));

        // Comparison with null must return false
        assertFalse("Comparison with null must be false", sdf1.equals(null));

        // Comparison with an unrelated type must return false
        assertFalse("Comparison with a non‑SafeSimpleDateFormat object must be false", sdf1.equals("yyyy-MM-dd"));
    }
}
