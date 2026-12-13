package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_maximum_6_SBDTest {

    @Test
    public void testMaximum() {
        // 1. Normal case – multiple values
        BigInteger[] many = {
                new BigInteger("5"),
                new BigInteger("10"),
                new BigInteger("3"),
                new BigInteger("8")
        };
        BigInteger resultMany = MathUtilities.maximum(many);
        assertEquals("Maximum of many values should be 10", new BigInteger("10"), resultMany);

        // 2. Single element array – should return that element
        BigInteger[] single = { new BigInteger("42") };
        BigInteger resultSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of single element array should be the element itself", new BigInteger("42"), resultSingle);

        // 3. Null entry – should throw IllegalArgumentException
        BigInteger[] withNull = {
                BigInteger.ONE,
                null,
                new BigInteger("100")
        };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null entry is present");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to maximum()", e.getMessage());
        }

        // 4. Null entry as the only element – also IllegalArgumentException
        BigInteger[] onlyNull = { null };
        try {
            MathUtilities.maximum(onlyNull);
            fail("Expected IllegalArgumentException when the only entry is null");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigInteger entry to maximum()", e.getMessage());
        }
    }
}
