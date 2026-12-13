package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SBUTest {

    @Test
    public void testMinimum() {
        // 1. Multiple values – verify the smallest is returned
        BigInteger[] many = {
                new BigInteger("12345678901234567890"),
                BigInteger.ONE,
                new BigInteger("99999999999999999999"),
                new BigInteger("-42")
        };
        BigInteger resultMany = MathUtilities.minimum(many);
        assertEquals("Minimum of multiple values should be -42", new BigInteger("-42"), resultMany);

        // 2. Single value – should return the same instance/value
        BigInteger single = new BigInteger("55555555555555555555");
        BigInteger resultSingle = MathUtilities.minimum(single);
        assertEquals("Minimum of a single element should be that element", single, resultSingle);

        // 3. Null entry – should throw IllegalArgumentException
        try {
            MathUtilities.minimum(new BigInteger("10"), null, new BigInteger("20"));
            fail("Expected IllegalArgumentException when a null BigInteger is supplied");
        } catch (IllegalArgumentException e) {
            // Expected exception, optionally verify the message
            assertTrue(e.getMessage().contains("null BigInteger"));
        }

        // 4. Empty array – the method will receive an empty array,
        //    which leads to an ArrayIndexOutOfBoundsException when accessing values[0].
        //    This is a design decision of the original method; we verify the behaviour.
        try {
            MathUtilities.minimum(new BigInteger[0]); // explicit empty BigInteger array to avoid overload ambiguity
            fail("Expected ArrayIndexOutOfBoundsException when no arguments are supplied");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected – nothing to assert further
        }
    }
}
