package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_equals_11_SBUTest {

    @Test
    public void testEquals() {
        // Create a SafeSimpleDateFormat instance
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Reflexive: an object must be equal to itself
        assertTrue("SafeSimpleDateFormat should be equal to itself", sdf.equals(sdf));

        // Comparison with null must be false
        assertFalse("SafeSimpleDateFormat must not be equal to null", sdf.equals(null));

        // Comparison with an object of a different type must be false
        assertFalse("SafeSimpleDateFormat must not be equal to a String", sdf.equals("yyyy-MM-dd"));

        // Comparison with another SafeSimpleDateFormat having the same pattern.
        // According to the implementation, equals delegates to the underlying DateFormat,
        // which does not consider two distinct instances equal, so this should be false.
        SafeSimpleDateFormat samePattern = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertFalse("Two distinct SafeSimpleDateFormat instances with the same pattern are not equal",
                sdf.equals(samePattern));

        // Comparison with another SafeSimpleDateFormat having a different pattern must be false
        SafeSimpleDateFormat differentPattern = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertFalse("SafeSimpleDateFormat with different pattern must not be equal",
                sdf.equals(differentPattern));
    }
}
