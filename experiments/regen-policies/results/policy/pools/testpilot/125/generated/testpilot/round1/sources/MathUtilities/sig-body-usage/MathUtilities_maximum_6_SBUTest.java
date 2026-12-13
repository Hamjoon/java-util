package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SBUTest {

    @Test
    public void testMaximum() {
        // 1. Typical case with several values
        BigInteger[] many = {BigInteger.ONE, new BigInteger("5"), BigInteger.TEN, new BigInteger("3")};
        BigInteger resultMany = MathUtilities.maximum(many);
        assertEquals("Maximum of mixed values should be TEN", BigInteger.TEN, resultMany);

        // 2. Single element array returns that element
        BigInteger[] single = {new BigInteger("42")};
        BigInteger resultSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of single-element array should be the element itself", new BigInteger("42"), resultSingle);

        // 3. Null element anywhere should cause IllegalArgumentException
        BigInteger[] withNull = {BigInteger.ONE, null, BigInteger.TEN};
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null entry is present");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null BigInteger entry"));
        }

        // 4. Null as the sole element should also cause IllegalArgumentException
        BigInteger[] onlyNull = {null};
        try {
            MathUtilities.maximum(onlyNull);
            fail("Expected IllegalArgumentException when the only entry is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null BigInteger entry"));
        }
    }
}
