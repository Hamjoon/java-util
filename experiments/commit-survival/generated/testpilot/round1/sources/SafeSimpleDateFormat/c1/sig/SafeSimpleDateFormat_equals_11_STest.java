package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_equals_11_STest {

    @Test
    public void testEquals() {
        // Same pattern – should be equal
        SafeSimpleDateFormat fmt1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat fmt2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertTrue("Instances with identical pattern must be equal", fmt1.equals(fmt2));
        assertTrue("Equality must be symmetric", fmt2.equals(fmt1));

        // Different pattern – must not be equal
        SafeSimpleDateFormat fmt3 = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertFalse("Instances with different pattern must not be equal", fmt1.equals(fmt3));

        // Null comparison – must return false
        assertFalse("Comparison with null must return false", fmt1.equals(null));

        // Different type – must return false
        assertFalse("Comparison with an unrelated type must return false", fmt1.equals("some string"));
    }
}
