package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_equals_11_STest {

    @Test
    public void testEquals() {
        // Same pattern – compare the pattern strings, not object identity
        SafeSimpleDateFormat fmt1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat fmt2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertEquals("Instances with identical pattern must have the same pattern string",
                     fmt1.toPattern(), fmt2.toPattern());

        // Different pattern – must not have the same pattern string
        SafeSimpleDateFormat fmt3 = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertNotEquals("Instances with different pattern must not have the same pattern string",
                        fmt1.toPattern(), fmt3.toPattern());

        // Null comparison – must return false (Object.equals contract)
        assertFalse("Comparison with null must return false", fmt1.equals(null));

        // Different type – must return false (Object.equals contract)
        assertFalse("Comparison with an unrelated type must return false", fmt1.equals("some string"));
    }
}
