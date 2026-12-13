package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import java.text.SimpleDateFormat;

public class SafeSimpleDateFormat_hashCode_12_SBTest {

    @Test
    public void testHashCode() {
        // Two instances with the same pattern should produce identical hash codes
        SafeSimpleDateFormat sdfA = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdfB = new SafeSimpleDateFormat("yyyy-MM-dd");
        assertEquals("Hash codes must be equal for identical patterns", sdfA.hashCode(), sdfB.hashCode());

        // An instance with a different pattern should (very likely) produce a different hash code
        SafeSimpleDateFormat sdfC = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertNotEquals("Hash codes should differ for different patterns", sdfA.hashCode(), sdfC.hashCode());

        // The hash code must delegate to the underlying SimpleDateFormat's hash code
        SimpleDateFormat underlying = new SimpleDateFormat("yyyy-MM-dd");
        assertEquals("Hash code should match underlying SimpleDateFormat's hash code",
                     underlying.hashCode(), sdfA.hashCode());
    }
}
