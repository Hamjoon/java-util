// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Locale;
import java.util.TimeZone;

/**
 * Tests for {@link SafeSimpleDateFormat#hashCode()}.
 */
public class SafeSimpleDateFormat_hashCode_12_STest {

    @Test
    public void testHashCode() {
        // Same pattern, same locale and timezone -> hash codes must be equal
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf1.setTimeZone(TimeZone.getTimeZone("UTC"));
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf2.setTimeZone(TimeZone.getTimeZone("UTC"));

        int hash1 = sdf1.hashCode();
        int hash2 = sdf2.hashCode();

        // Consistency: repeated calls return the same value
        assertEquals("hashCode should be consistent across invocations", hash1, sdf1.hashCode());

        // Equality of hash codes for equal configurations
        assertEquals("Two instances with identical configuration must have the same hashCode", hash1, hash2);

        // Different pattern -> hash codes should differ (high probability)
        SafeSimpleDateFormat sdf3 = new SafeSimpleDateFormat("MM/dd/yyyy", Locale.US);
        sdf3.setTimeZone(TimeZone.getTimeZone("UTC"));
        int hash3 = sdf3.hashCode();
        assertNotEquals("Different pattern should produce a different hashCode", hash1, hash3);

        // Different locale -> hash codes should differ
        SafeSimpleDateFormat sdf4 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.FRANCE);
        sdf4.setTimeZone(TimeZone.getTimeZone("UTC"));
        int hash4 = sdf4.hashCode();
        assertNotEquals("Different locale should produce a different hashCode", hash1, hash4);

        // Different timezone -> hash codes should differ
        SafeSimpleDateFormat sdf5 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf5.setTimeZone(TimeZone.getTimeZone("PST"));
        int hash5 = sdf5.hashCode();
        assertNotEquals("Different timezone should produce a different hashCode", hash1, hash5);
    }
}
