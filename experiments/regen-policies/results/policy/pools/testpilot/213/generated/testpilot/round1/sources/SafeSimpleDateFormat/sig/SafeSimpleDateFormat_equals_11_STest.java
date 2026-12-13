package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Locale;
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

        // Same pattern, explicit locale (US)
        SafeSimpleDateFormat sdfUS1 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US);
        SafeSimpleDateFormat sdfUS2 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US);

        // Same pattern, different locale (UK)
        SafeSimpleDateFormat sdfUK = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.UK);

        // Same pattern & locale, but different timezone
        SafeSimpleDateFormat sdfUS_TZ1 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdfUS_TZ1.setTimeZone(TimeZone.getTimeZone("GMT"));
        SafeSimpleDateFormat sdfUS_TZ2 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdfUS_TZ2.setTimeZone(TimeZone.getTimeZone("GMT+1"));

        // Reflexive
        assertTrue("Object must be equal to itself", sdfA.equals(sdfA));

        // Symmetric & consistent for identical configuration
        assertTrue("Two instances with same pattern, locale and timezone should be equal", sdfA.equals(sdfB));
        assertTrue("Equality must be symmetric", sdfB.equals(sdfA));

        // Different pattern -> not equal
        assertFalse("Different pattern should make instances unequal", sdfA.equals(sdfDiffPattern));

        // Different locale -> not equal
        assertFalse("Different locale should make instances unequal", sdfUS1.equals(sdfUK));
        assertFalse("Equality must be symmetric for different locales", sdfUK.equals(sdfUS1));

        // Same locale & pattern -> equal
        assertTrue("Same locale and pattern should be equal", sdfUS1.equals(sdfUS2));

        // Different timezone -> not equal
        assertFalse("Different timezone should make instances unequal", sdfUS_TZ1.equals(sdfUS_TZ2));
        assertFalse("Equality must be symmetric for different timezones", sdfUS_TZ2.equals(sdfUS_TZ1));

        // Null comparison
        assertFalse("Instance must not be equal to null", sdfA.equals(null));

        // Different class comparison
        assertFalse("Instance must not be equal to an object of another class", sdfA.equals("some string"));
    }
}
