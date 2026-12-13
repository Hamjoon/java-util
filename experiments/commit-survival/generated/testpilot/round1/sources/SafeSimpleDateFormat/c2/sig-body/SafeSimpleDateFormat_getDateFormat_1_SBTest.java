package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.text.SimpleDateFormat;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_getDateFormat_1_SBTest {

    @Test
    public void testGetDateFormat() {
        // Same format string should return the same SimpleDateFormat instance (cached)
        String formatA = "yyyy-MM-dd";
        SimpleDateFormat sdfA1 = SafeSimpleDateFormat.getDateFormat(formatA);
        SimpleDateFormat sdfA2 = SafeSimpleDateFormat.getDateFormat(formatA);

        assertNotNull("First formatter should not be null", sdfA1);
        assertNotNull("Second formatter should not be null", sdfA2);
        // Verify that the pattern is correctly set
        assertEquals("Pattern should match the requested format", formatA, sdfA1.toPattern());
        // Verify caching – the same instance is returned
        assertSame("Same format string should return the same cached instance", sdfA1, sdfA2);

        // Different format strings should yield different SimpleDateFormat instances
        String formatB = "MM/dd/yyyy";
        SimpleDateFormat sdfB = SafeSimpleDateFormat.getDateFormat(formatB);
        assertNotNull("Formatter for a different pattern should not be null", sdfB);
        assertEquals("Pattern should match the second requested format", formatB, sdfB.toPattern());
        assertNotSame("Different format strings should not share the same instance", sdfA1, sdfB);
    }
}
