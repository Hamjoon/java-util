package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_hashCode_12_SBTest {

    @Test
    public void testHashCode() {
        // Two instances with the same pattern must produce the same hash code
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");

        int hash1 = sdf1.hashCode();
        int hash2 = sdf2.hashCode();

        // Consistency: repeated calls return the same value
        assertEquals("hashCode should be consistent across calls", hash1, sdf1.hashCode());
        assertEquals("hashCode should be consistent across calls", hash2, sdf2.hashCode());

        // Equality of hash codes for equal patterns
        assertEquals("Two SafeSimpleDateFormat objects with the same pattern must have equal hash codes", hash1, hash2);

        // Different pattern should (very likely) give a different hash code
        SafeSimpleDateFormat sdf3 = new SafeSimpleDateFormat("dd/MM/yyyy");
        int hash3 = sdf3.hashCode();

        // Not asserting inequality strictly (hash collisions are theoretically possible),
        // but we can assert that at least one of the hash codes differs.
        assertTrue("Hash code for a different pattern should differ from the original",
                hash3 != hash1 || hash3 != hash2);
    }
}
