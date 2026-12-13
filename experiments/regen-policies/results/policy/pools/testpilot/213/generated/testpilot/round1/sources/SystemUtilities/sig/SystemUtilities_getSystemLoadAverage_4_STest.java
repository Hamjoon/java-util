// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.SystemUtilities
// public static double getSystemLoadAverage()
public class SystemUtilities_getSystemLoadAverage_4_STest {

    @Test
    public void testGetSystemLoadAverage() {
        double load = SystemUtilities.getSystemLoadAverage();

        // The method should never return NaN.
        assertFalse("Load average should not be NaN", Double.isNaN(load));

        // According to the JDK contract, the value is either -1.0 (unsupported) or a non‑negative number.
        assertTrue("Load average should be -1.0 (unsupported) or non‑negative",
                load == -1.0 || load >= 0.0);
    }
}
