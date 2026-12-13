package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

import java.text.SimpleDateFormat;

/**
 * Tests for {@link SafeSimpleDateFormat#hashCode()}.
 */
public class SafeSimpleDateFormat_hashCode_12_SBUTest {

    @Test
    public void testHashCode() {
        // Same pattern should yield identical hash codes
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        SafeSimpleDateFormat safeFormat1 = new SafeSimpleDateFormat(pattern);
        SafeSimpleDateFormat safeFormat2 = new SafeSimpleDateFormat(pattern);

        // Underlying SimpleDateFormat hash code for the same pattern
        int expectedHash = new SimpleDateFormat(pattern).hashCode();

        // Verify that each SafeSimpleDateFormat returns the same hash as the underlying SimpleDateFormat
        assertEquals("SafeSimpleDateFormat hashCode should match SimpleDateFormat hashCode",
                expectedHash, safeFormat1.hashCode());

        // Verify that two SafeSimpleDateFormat instances with the same pattern are equal in hash code
        assertEquals("Two SafeSimpleDateFormat instances with identical patterns must have equal hash codes",
                safeFormat1.hashCode(), safeFormat2.hashCode());

        // Different pattern should (very likely) produce a different hash code
        SafeSimpleDateFormat safeFormatDifferent = new SafeSimpleDateFormat("MM/dd/yyyy");
        assertNotEquals("Different patterns should result in different hash codes",
                safeFormat1.hashCode(), safeFormatDifferent.hashCode());
    }
}
