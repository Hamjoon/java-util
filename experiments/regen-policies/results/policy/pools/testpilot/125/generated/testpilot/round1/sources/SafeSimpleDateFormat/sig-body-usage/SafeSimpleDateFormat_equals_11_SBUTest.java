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

        // A SimpleDateFormat with the same pattern should be considered equal
        SimpleDateFormat samePattern = new SimpleDateFormat("yyyy-MM-dd");
        assertTrue("SafeSimpleDateFormat should be equal to SimpleDateFormat with same pattern",
                safe.equals(samePattern));

        // A SimpleDateFormat with a different pattern must not be equal
        SimpleDateFormat differentPattern = new SimpleDateFormat("MM/dd/yyyy");
        assertFalse("SafeSimpleDateFormat should not be equal to SimpleDateFormat with different pattern",
                safe.equals(differentPattern));

        // Comparing to an object of an unrelated type must return false
        assertFalse("SafeSimpleDateFormat should not be equal to a String",
                safe.equals("yyyy-MM-dd"));

        // Comparing to null must return false
        assertFalse("SafeSimpleDateFormat should not be equal to null",
                safe.equals(null));

        // Comparing to another SafeSimpleDateFormat (even with same pattern) should be false,
        // because the underlying equals delegates to SimpleDateFormat.equals(Object)
        SafeSimpleDateFormat anotherSafe = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertFalse("SafeSimpleDateFormat should not be equal to another SafeSimpleDateFormat",
                safe.equals(anotherSafe));
    }
}
