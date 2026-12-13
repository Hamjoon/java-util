package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TimeZone;

/**
 * Tests the {@code equals(Object)} implementation of {@link SafeSimpleDateFormat}.
 */
public class SafeSimpleDateFormat_equals_11_STest {

    @Test
    public void testEquals() {
        // Same pattern, default locale & timezone
        SafeSimpleDateFormat sdfA = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdfB = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Different pattern
        SafeSimpleDateFormat sdfDiffPattern = new SafeSimpleDateFormat("dd/MM/yyyy");

        // Same pattern & default locale, but different timezone
        SafeSimpleDateFormat sdfTZ1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdfTZ1.setTimeZone(TimeZone.getTimeZone("GMT"));
        SafeSimpleDateFormat sdfTZ2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        sdfTZ2.setTimeZone(TimeZone.getTimeZone("GMT+1"));

        // Reflexive
        assertTrue("Object must be equal to itself", sdfA.equals(sdfA));

        // Symmetric & consistent for identical configuration
        assertTrue("Two instances with same pattern, locale and timezone should be equal", sdfA.equals(sdfB));
        assertTrue("Equality must be symmetric", sdfB.equals(sdfA));

        // Different pattern -> not equal
        assertFalse("Different pattern should make instances unequal", sdfA.equals(sdfDiffPattern));

        // Different timezone -> not equal
        assertFalse("Different timezone should make instances unequal", sdfTZ1.equals(sdfTZ2));
        assertFalse("Equality must be symmetric for different timezones", sdfTZ2.equals(sdfTZ1));

        // Null comparison
        assertFalse("Instance must not be equal to null", sdfA.equals(null));

        // Different class comparison
        assertFalse("Instance must not be equal to an object of another class", sdfA.equals("some string"));
    }
}
