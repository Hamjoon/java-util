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
        assertEquals("Hash code should be consistent across calls", hash1, sdf1.hashCode());
        assertEquals("Hash code should be consistent across calls", hash2, sdf2.hashCode());

        // Equality of hash codes for equal patterns
        assertEquals("Hash codes for identical patterns must be equal", hash1, hash2);

        // Different pattern should (very likely) give a different hash code
        SafeSimpleDateFormat sdf3 = new SafeSimpleDateFormat("MM/dd/yyyy");
        int hash3 = sdf3.hashCode();

        // Not guaranteed by contract, but for typical SimpleDateFormat implementations the hash differs
        assertNotEquals("Hash codes for different patterns should differ", hash1, hash3);
    }
}
