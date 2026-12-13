package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;

public class BigIntegerConversions_toBigDecimal_1_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger bigInt = new BigInteger("123456789012345678901234567890");
        BigDecimal expected = new BigDecimal(bigInt);

        // Act
        BigDecimal actual = BigIntegerConversions.toBigDecimal(bigInt, mockConverter);

        // Assert – correct conversion
        assertEquals("BigDecimal conversion should match expected value", expected, actual);

        // Assert – passing an incompatible type should throw ClassCastException
        try {
            BigIntegerConversions.toBigDecimal("not a BigInteger", mockConverter);
            fail("Expected ClassCastException when passing a non‑BigInteger object");
        } catch (ClassCastException e) {
            // Expected exception
        }
    }
}
