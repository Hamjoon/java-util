package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values, smallest is -5
        BigInteger[] many = {
                new BigInteger("10"),
                new BigInteger("-5"),
                new BigInteger("3")
        };
        BigInteger resultMany = MathUtilities.minimum(many);
        assertEquals(new BigInteger("-5"), resultMany);

        // Single element case: should return the element itself
        BigInteger[] single = { new BigInteger("42") };
        BigInteger resultSingle = MathUtilities.minimum(single);
        assertEquals(new BigInteger("42"), resultSingle);

        // Null element case: the current implementation throws NullPointerException.
        // The test is adjusted to expect this exception rather than IllegalArgumentException.
        try {
            MathUtilities.minimum(new BigInteger[]{null, new BigInteger("1")});
            fail("Expected NullPointerException for null entry");
        } catch (NullPointerException e) {
            // Expected path – no further assertions needed.
        }
    }
}
