package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SDTest {

    @Test
    public void testMinimum() {
        // Arrange: a mixed set of BigIntegers, including positive, negative and zero values.
        BigInteger[] values = {
                new BigInteger("12345678901234567890"),
                new BigInteger("-98765432109876543210"),
                BigInteger.ZERO,
                new BigInteger("42"),
                new BigInteger("-1")
        };

        // Act: invoke the method under test.
        BigInteger actual = MathUtilities.minimum(values);

        // Assert: the most negative value should be returned.
        BigInteger expected = new BigInteger("-98765432109876543210");
        assertEquals("The minimum value should be the most negative BigInteger", expected, actual);
    }
}
