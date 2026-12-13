package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_hashCode_12_STest {

    @Test
    public void testHashCode() {
        // Two instances with the same pattern should have identical hash codes
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertEquals("Hash codes must be equal for identical patterns", sdf1.hashCode(), sdf2.hashCode());

        // The hash code must be stable across multiple invocations on the same instance
        int firstHash = sdf1.hashCode();
        int secondHash = sdf1.hashCode();
        assertEquals("Hash code must be consistent across calls", firstHash, secondHash);

        // Instances with different patterns should (very likely) have different hash codes
        SafeSimpleDateFormat sdf3 = new SafeSimpleDateFormat("dd/MM/yyyy");
        // It's possible (though extremely unlikely) for two different objects to have the same hash code,
        // so we use assertNotEquals with a helpful message rather than a hard failure on a hash collision.
        assertNotEquals("Different patterns should produce different hash codes", sdf1.hashCode(), sdf3.hashCode());
    }
}
