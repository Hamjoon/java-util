package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link SafeSimpleDateFormat#equals(Object)}.
 */
public class SafeSimpleDateFormat_equals_11_SBTest {

    @Test
    public void testEquals() {
        // Same pattern – two SafeSimpleDateFormat instances should be equal
        SafeSimpleDateFormat ssd1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat ssd2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertTrue("Two SafeSimpleDateFormat objects with the same pattern must be equal", ssd1.equals(ssd2));

        // Same pattern – SafeSimpleDateFormat should be equal to a plain SimpleDateFormat
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        assertTrue("SafeSimpleDateFormat must be equal to SimpleDateFormat with the same pattern", ssd1.equals(sdf));

        // Different pattern – should not be equal
        SafeSimpleDateFormat ssdDiff = new SafeSimpleDateFormat("MM/dd/yyyy");
        assertFalse("SafeSimpleDateFormat with a different pattern must not be equal", ssd1.equals(ssdDiff));

        // Null – must return false
        assertFalse("SafeSimpleDateFormat must not be equal to null", ssd1.equals(null));
    }
}
