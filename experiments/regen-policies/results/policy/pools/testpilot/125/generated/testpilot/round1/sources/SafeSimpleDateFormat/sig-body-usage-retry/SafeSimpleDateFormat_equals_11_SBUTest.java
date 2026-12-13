package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.text.SimpleDateFormat;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_equals_11_SBUTest {

    @Test
    public void testEquals() {
        // Arrange: create a SafeSimpleDateFormat with a known pattern
        SafeSimpleDateFormat safe = new SafeSimpleDateFormat("yyyy-MM-dd");

        // A SimpleDateFormat with the same pattern is NOT considered equal
        // (SafeSimpleDateFormat does not delegate equals to SimpleDateFormat)
        SimpleDateFormat samePattern = new SimpleDateFormat("yyyy-MM-dd");
        assertFalse("SafeSimpleDateFormat should NOT be equal to SimpleDateFormat with same pattern",
                safe.equals(samePattern));

        // A SimpleDateFormat with a different pattern must also not be equal
        SimpleDateFormat differentPattern = new SimpleDateFormat("MM/dd/yyyy");
        assertFalse("SafeSimpleDateFormat should not be equal to SimpleDateFormat with different pattern",
                safe.equals(differentPattern));

        // Comparing to an object of an unrelated type must return false
        assertFalse("SafeSimpleDateFormat should not be equal to a String",
                safe.equals("yyyy-MM-dd"));

        // Comparing to null must return false
        assertFalse("SafeSimpleDateFormat should not be equal to null",
                safe.equals(null));

        // Comparing to another SafeSimpleDateFormat with the same pattern SHOULD be true,
        // because SafeSimpleDateFormat overrides equals to compare the underlying pattern.
        SafeSimpleDateFormat anotherSafe = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertTrue("SafeSimpleDateFormat should be equal to another SafeSimpleDateFormat with the same pattern",
                safe.equals(anotherSafe));

        // And a SafeSimpleDateFormat with a different pattern must be false
        SafeSimpleDateFormat differentSafe = new SafeSimpleDateFormat("MM/dd/yyyy");
        assertFalse("SafeSimpleDateFormat should not be equal to another SafeSimpleDateFormat with a different pattern",
                safe.equals(differentSafe));
    }
}
