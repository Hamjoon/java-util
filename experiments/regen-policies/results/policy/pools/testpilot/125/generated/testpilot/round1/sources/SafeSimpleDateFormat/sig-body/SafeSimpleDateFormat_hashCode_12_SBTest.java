package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;

public class SafeSimpleDateFormat_hashCode_12_SBTest {

    @Test
    public void testHashCode() {
        // Two instances with the same pattern should have identical hash codes
        SafeSimpleDateFormat sdfSame1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdfSame2 = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertEquals("Hash codes should be equal for identical patterns",
                     sdfSame1.hashCode(), sdfSame2.hashCode());

        // Instances with different patterns should (very likely) have different hash codes
        SafeSimpleDateFormat sdfDiff = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertNotEquals("Hash codes should differ for different patterns",
                        sdfSame1.hashCode(), sdfDiff.hashCode());
    }
}
