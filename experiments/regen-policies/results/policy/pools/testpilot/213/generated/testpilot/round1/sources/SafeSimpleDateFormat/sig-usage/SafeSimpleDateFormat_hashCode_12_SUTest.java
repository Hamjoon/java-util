package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SafeSimpleDateFormat_hashCode_12_SUTest {

    @Test
    public void testHashCode() {
        // Two instances with the same pattern should have identical hash codes
        SafeSimpleDateFormat sdfA = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdfB = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Consistency: repeated calls return the same value
        int firstHash = sdfA.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, sdfA.hashCode());

        // Equality of hash codes for equal configurations
        assertThat("Instances with identical pattern must have same hashCode",
                sdfA.hashCode(), Matchers.is(sdfB.hashCode()));

        // Different pattern should (very likely) produce a different hash code
        SafeSimpleDateFormat sdfC = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertThat("Instances with different pattern should have different hashCode",
                sdfA.hashCode(), Matchers.not(sdfC.hashCode()));
    }
}
