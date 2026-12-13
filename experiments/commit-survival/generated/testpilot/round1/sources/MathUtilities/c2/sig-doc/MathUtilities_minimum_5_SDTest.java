package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class MathUtilities_minimum_5_SDTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive, negative and zero values
        BigInteger[] mixed = {
                new BigInteger("12345678901234567890"),
                new BigInteger("-98765432109876543210"),
                new BigInteger("0"),
                new BigInteger("42")
        };
        BigInteger result = MathUtilities.minimum(mixed);
        assertEquals(new BigInteger("-98765432109876543210"), result);

        // Single‑element array – the method should return that element
        BigInteger[] single = { new BigInteger("999") };
        assertEquals(new BigInteger("999"), MathUtilities.minimum(single));

        // Array containing duplicate minimum values – the first occurrence is irrelevant,
        // the returned value must still be the smallest one
        BigInteger[] duplicates = {
                new BigInteger("5"),
                new BigInteger("-1"),
                new BigInteger("-1"),
                new BigInteger("10")
        };
        assertEquals(new BigInteger("-1"), MathUtilities.minimum(duplicates));
    }
}
