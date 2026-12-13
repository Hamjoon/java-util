package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.text.SimpleDateFormat;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_getDateFormat_1_SBTest {

    @Test
    public void testGetDateFormat() {
        // Same pattern should return the same SimpleDateFormat instance (cached per thread)
        String patternA = "yyyy-MM-dd";
        SimpleDateFormat sdfA1 = SafeSimpleDateFormat.getDateFormat(patternA);
        SimpleDateFormat sdfA2 = SafeSimpleDateFormat.getDateFormat(patternA);

        assertNotNull("Formatter should not be null", sdfA1);
        assertSame("Same pattern should return the same cached instance", sdfA1, sdfA2);
        assertEquals("Formatter should retain the supplied pattern", patternA, sdfA1.toPattern());

        // Different pattern should return a different instance
        String patternB = "MM/dd/yyyy";
        SimpleDateFormat sdfB = SafeSimpleDateFormat.getDateFormat(patternB);

        assertNotNull("Formatter for second pattern should not be null", sdfB);
        assertNotSame("Different patterns should not share the same instance", sdfA1, sdfB);
        assertEquals("Formatter should retain its own pattern", patternB, sdfB.toPattern());

        // Verify that the cached instance for patternA is still the same after requesting another pattern
        SimpleDateFormat sdfA3 = SafeSimpleDateFormat.getDateFormat(patternA);
        assertSame("Cached instance for original pattern must remain unchanged", sdfA1, sdfA3);
    }
}
