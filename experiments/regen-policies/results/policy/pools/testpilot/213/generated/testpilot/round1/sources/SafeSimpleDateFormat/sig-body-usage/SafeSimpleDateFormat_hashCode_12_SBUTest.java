package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

/**
 * Tests the {@code hashCode()} implementation of {@link SafeSimpleDateFormat}.
 * The method should delegate to the underlying {@link java.text.SimpleDateFormat}
 * instance created from the format pattern.
 */
public class SafeSimpleDateFormat_hashCode_12_SBUTest {

    @Test
    public void testHashCode() {
        // Same pattern for all instances
        String pattern = "yyyy-MM-dd HH:mm:ss";

        // SafeSimpleDateFormat instances
        SafeSimpleDateFormat safeFormat1 = new SafeSimpleDateFormat(pattern);
        SafeSimpleDateFormat safeFormat2 = new SafeSimpleDateFormat(pattern);

        // Direct java.text.SimpleDateFormat instance for comparison
        SimpleDateFormat javaFormat = new SimpleDateFormat(pattern);

        // 1. hashCode should be identical to the underlying SimpleDateFormat's hashCode
        assertEquals("SafeSimpleDateFormat hashCode must match underlying SimpleDateFormat",
                javaFormat.hashCode(), safeFormat1.hashCode());

        // 2. Two SafeSimpleDateFormat objects with the same pattern must have equal hashCodes
        assertEquals("Two SafeSimpleDateFormat objects with identical patterns should have equal hashCodes",
                safeFormat1.hashCode(), safeFormat2.hashCode());

        // 3. Different pattern should yield a different hashCode (high probability)
        SafeSimpleDateFormat safeFormatDiff = new SafeSimpleDateFormat("MM/dd/yyyy");
        assertNotEquals("SafeSimpleDateFormat objects with different patterns should have different hashCodes",
                safeFormat1.hashCode(), safeFormatDiff.hashCode());
    }
}
