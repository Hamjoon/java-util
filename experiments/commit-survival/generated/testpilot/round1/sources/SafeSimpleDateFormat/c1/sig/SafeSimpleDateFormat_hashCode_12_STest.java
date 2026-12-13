package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_hashCode_12_STest {

    @Test
    public void testHashCode() {
        // Two instances with the same pattern should have identical hash codes
        SafeSimpleDateFormat fmtA = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat fmtB = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertEquals("Hash codes must be equal for identical patterns", fmtA.hashCode(), fmtB.hashCode());

        // The hash code must be stable across multiple invocations on the same instance
        int firstHash = fmtA.hashCode();
        int secondHash = fmtA.hashCode();
        assertEquals("Hash code must be consistent across calls", firstHash, secondHash);

        // Instances with different patterns should (very likely) have different hash codes
        SafeSimpleDateFormat fmtC = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertNotEquals("Hash codes should differ for different patterns", fmtA.hashCode(), fmtC.hashCode());
    }
}
