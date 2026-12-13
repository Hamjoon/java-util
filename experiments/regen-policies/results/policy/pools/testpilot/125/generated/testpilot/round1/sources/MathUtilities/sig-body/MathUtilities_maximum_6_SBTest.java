package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SBTest {

    @Test
    public void testMaximum() {
        // 1. Single element returns the element itself
        BigInteger single = new BigInteger("42");
        assertEquals(single, MathUtilities.maximum(single));

        // 2. Multiple elements – verify the greatest value is returned
        BigInteger a = new BigInteger("-10");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("12345678901234567890");
        BigInteger d = new BigInteger("99999999999999999999");
        BigInteger max = MathUtilities.maximum(a, b, c, d);
        assertThat(max, Matchers.is(d));

        // 3. Null entry anywhere in the array should cause IllegalArgumentException
        try {
            MathUtilities.maximum(a, null, d);
            fail("Expected IllegalArgumentException for null entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null BigInteger entry"));
        }

        // 4. All nulls – also IllegalArgumentException (first element null)
        try {
            MathUtilities.maximum((BigInteger) null);
            fail("Expected IllegalArgumentException for single null entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null BigInteger entry"));
        }
    }
}
