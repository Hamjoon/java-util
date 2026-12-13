// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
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
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US, TimeZone.getTimeZone("UTC"));
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US, TimeZone.getTimeZone("UTC"));

        int hash1 = sdf1.hashCode();
        int hash2 = sdf2.hashCode();

        // Consistency: repeated calls return the same value
        assertEquals("hashCode should be consistent across invocations", hash1, sdf1.hashCode());

        // Equality of hash codes for equal configurations
        assertEquals("Two instances with identical configuration must have the same hashCode", hash1, hash2);

        // Different pattern -> hash codes should differ (high probability)
        SafeSimpleDateFormat sdf3 = new SafeSimpleDateFormat("MM/dd/yyyy", Locale.US, TimeZone.getTimeZone("UTC"));
        int hash3 = sdf3.hashCode();
        assertNotEquals("Different pattern should produce a different hashCode", hash1, hash3);

        // Different locale -> hash codes should differ
        SafeSimpleDateFormat sdf4 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.FRANCE, TimeZone.getTimeZone("UTC"));
        int hash4 = sdf4.hashCode();
        assertNotEquals("Different locale should produce a different hashCode", hash1, hash4);

        // Different timezone -> hash codes should differ
        SafeSimpleDateFormat sdf5 = new SafeSimpleDateFormat("yyyy-MM-dd", Locale.US, TimeZone.getTimeZone("PST"));
        int hash5 = sdf5.hashCode();
        assertNotEquals("Different timezone should produce a different hashCode", hash1, hash5);
    }
}
