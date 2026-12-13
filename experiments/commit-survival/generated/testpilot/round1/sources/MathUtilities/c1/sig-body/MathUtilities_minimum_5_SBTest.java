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

        // Null element case: should throw IllegalArgumentException with the expected message
        try {
            MathUtilities.minimum(new BigInteger[]{null, new BigInteger("1")});
            fail("Expected IllegalArgumentException for null entry");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to minimum()", e.getMessage());
        }
    }
}
