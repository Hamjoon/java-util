package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

/**
 * Tests for {@link SafeSimpleDateFormat#getDateFormat(String)}.
 * The method is expected to return a non‑null {@link SimpleDateFormat}
 * configured with the supplied pattern and to cache instances per pattern.
 */
public class SafeSimpleDateFormat_getDateFormat_1_STest {

    @Test
    public void testGetDateFormat() {
        // First request for a pattern
        SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertNotNull("First format should not be null", fmt1);
        assertEquals("Pattern should be set correctly", "yyyy-MM-dd", fmt1.toPattern());

        // Second request for the same pattern – should return the cached instance
        SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd");
        assertNotNull("Second format should not be null", fmt2);
        assertSame("Same pattern should return the same SimpleDateFormat instance", fmt1, fmt2);

        // Request for a different pattern – should return a different instance
        SimpleDateFormat fmt3 = SafeSimpleDateFormat.getDateFormat("MM/dd/yyyy");
        assertNotNull("Different pattern format should not be null", fmt3);
        assertEquals("Pattern should be set correctly for the new format", "MM/dd/yyyy", fmt3.toPattern());
        assertNotSame("Different pattern should not share the same SimpleDateFormat instance", fmt1, fmt3);
    }
}
