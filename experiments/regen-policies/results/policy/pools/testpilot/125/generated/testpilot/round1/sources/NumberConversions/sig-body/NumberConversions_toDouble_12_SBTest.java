package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link NumberConversions#toDouble(Object, Converter)}.
 */
public class NumberConversions_toDouble_12_SBTest {

    @Test
    public void testToDouble() {
        // Arrange: a set of Number instances and their expected double values
        Object[] numbers = new Object[] {
                Integer.valueOf(42),
                Long.valueOf(123456789L),
                Float.valueOf(3.14f),
                Double.valueOf(-2.71828),
                new BigDecimal("12345.6789"),
                new BigInteger("9876543210")
        };
        double[] expected = new double[] {
                42.0,
                123456789.0,
                3.14,
                -2.71828,
                12345.6789,
                9876543210.0
        };

        // Act & Assert: verify each conversion yields the correct double value
        for (int i = 0; i < numbers.length; i++) {
            double result = NumberConversions.toDouble(numbers[i], Mockito.mock(Converter.class));
            assertEquals("Conversion failed for " + numbers[i].getClass().getSimpleName(),
                    expected[i], result, 0.000001);
        }

        // Additional check: passing a non‑Number should throw a ClassCastException
        try {
            NumberConversions.toDouble("not a number", Mockito.mock(Converter.class));
            fail("Expected ClassCastException when converting a non‑Number");
        } catch (ClassCastException expectedException) {
            // expected path
        }

        // Null handling: a null argument should also result in a NullPointerException
        try {
            NumberConversions.toDouble(null, Mockito.mock(Converter.class));
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expectedException) {
            // expected path
        }
    }
}
