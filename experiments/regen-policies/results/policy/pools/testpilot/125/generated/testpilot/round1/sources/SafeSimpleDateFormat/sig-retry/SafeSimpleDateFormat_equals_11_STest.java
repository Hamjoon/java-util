package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_equals_11_STest {

    @Test
    public void testEquals() {
        // Same pattern – SafeSimpleDateFormat does NOT override equals, so different instances are NOT equal
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertFalse("Objects with identical pattern should NOT be equal (default Object.equals)", sdf1.equals(sdf2));
        assertTrue("Equality should be reflexive", sdf1.equals(sdf1));

        // Different pattern – should not be equal
        SafeSimpleDateFormat sdf3 = new SafeSimpleDateFormat("MM/dd/yyyy");
        assertFalse("Objects with different pattern should not be equal", sdf1.equals(sdf3));

        // Null – should not be equal
        assertFalse("Object should not be equal to null", sdf1.equals(null));

        // Different class – should not be equal
        assertFalse("Object should not be equal to an instance of another class", sdf1.equals("yyyy-MM-dd"));
    }
}
