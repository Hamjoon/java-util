package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

public class BigIntegerConversions_toBigDecimal_1_STest {

    @Test
    public void testToBigDecimal() {
        // 1. Null input should return null (no conversion possible)
        assertNull("Converting null should yield null", BigIntegerConversions.toBigDecimal(null, null));

        // 2. Direct BigInteger conversion – should produce an equal BigDecimal
        BigInteger bigInt = new BigInteger("123456789012345678901234567890");
        BigDecimal fromBigInt = BigIntegerConversions.toBigDecimal(bigInt, null);
        assertEquals("BigInteger should be converted to an equal BigDecimal",
                new BigDecimal(bigInt), fromBigInt);

        // 3. String conversion – numeric string should be parsed correctly
        String numericString = "98765.4321";
        BigDecimal fromString = BigIntegerConversions.toBigDecimal(numericString, null);
        assertEquals("String numeric value should be parsed to BigDecimal",
                new BigDecimal(numericString), fromString);

        // 4. Long conversion – should be converted via BigDecimal.valueOf(long)
        Long longValue = 42L;
        BigDecimal fromLong = BigIntegerConversions.toBigDecimal(longValue, null);
        assertEquals("Long value should be converted to BigDecimal via valueOf",
                BigDecimal.valueOf(longValue), fromLong);
    }
}
