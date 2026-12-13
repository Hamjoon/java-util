package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;

import java.text.SimpleDateFormat;

import static org.junit.Assert.*;

public class SafeSimpleDateFormat_getDateFormat_1_STest {

    @Test
    public void testGetDateFormat() {
        // Verify that the returned SimpleDateFormat has the requested pattern
        String pattern = "yyyy-MM-dd HH:mm:ss";
        SimpleDateFormat sdf1 = SafeSimpleDateFormat.getDateFormat(pattern);
        assertNotNull("SimpleDateFormat should not be null", sdf1);
        assertEquals("Pattern should match the requested format", pattern, sdf1.toPattern());

        // Verify that subsequent calls with the same pattern on the same thread return the same instance
        SimpleDateFormat sdf2 = SafeSimpleDateFormat.getDateFormat(pattern);
        assertSame("Subsequent calls with the same pattern should return the same instance", sdf1, sdf2);

        // Verify that a different pattern yields a different SimpleDateFormat instance
        String otherPattern = "MM/dd/yyyy";
        SimpleDateFormat sdfOther = SafeSimpleDateFormat.getDateFormat(otherPattern);
        assertNotNull("SimpleDateFormat for other pattern should not be null", sdfOther);
        assertEquals("Other pattern should be set correctly", otherPattern, sdfOther.toPattern());
        assertNotSame("Different patterns should produce different SimpleDateFormat instances", sdf1, sdfOther);
    }
}
