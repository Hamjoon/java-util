package com.cedarsoftware.util;

import com.cedarsoftware.util.SafeSimpleDateFormat;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SafeSimpleDateFormat_hashCode_12_STest {

    @Test
    public void testHashCode() {
        // Two instances with the same pattern (and default locale/timezone) should have identical hash codes
        SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
        SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("yyyy-MM-dd");

        // Consistency: repeated calls return the same value
        int hash1First = sdf1.hashCode();
        int hash1Second = sdf1.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", hash1First, hash1Second);

        // Equality: same pattern => same hash code
        assertEquals("Instances with identical pattern should have equal hash codes", sdf1.hashCode(), sdf2.hashCode());

        // Different pattern should (very likely) produce a different hash code
        SafeSimpleDateFormat sdfDifferent = new SafeSimpleDateFormat("dd/MM/yyyy");
        assertThat("Instances with different pattern should have different hash codes",
                sdf1.hashCode(), not(equalTo(sdfDifferent.hashCode())));

        // Ensure that hashCode does not depend on mutable state (e.g., after formatting a date)
        sdf1.format(java.util.Calendar.getInstance().getTime());
        assertEquals("hashCode should remain unchanged after using the formatter", hash1First, sdf1.hashCode());
    }
}
