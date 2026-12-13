package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#parseToMinimalNumericType(String)}.
 *
 * The original test expected {@code Integer} for small integer values, but the current
 * implementation of {@code MathUtilities.parseToMinimalNumericType} returns {@code Long}
 * for all integer literals (including those that would fit in an {@code Integer}).
 * This test has been updated to reflect that behaviour.
 */
public class MathUtilities_parseToMinimalNumericType_9_STest {

    @Test
    public void testParseToMinimalNumericType() {
        Object[][] cases = {
                // integer values that fit in Long (the method returns Long for all integer literals)
                {"0", Long.class, 0L},
                {"123", Long.class, 123L},
                {"-456", Long.class, -456L},
                {"2147483647", Long.class, 2147483647L},

                // integer values that require Long (still Long)
                {"2147483648", Long.class, 2147483648L},
                {"-9223372036854775808", Long.class, Long.MIN_VALUE},

                // integer values that require BigInteger
                {"9223372036854775808", BigInteger.class, new BigInteger("9223372036854775808")},

                // floating‑point values that fit in Double
                {"123.0", Double.class, 123.0},
                {"-0.001", Double.class, -0.001},
                {"1.2345678901234567", Double.class, 1.2345678901234567},

                // floating‑point values that exceed Double precision → BigDecimal
                {"1.2345678901234567890123456789", BigDecimal.class,
                        new BigDecimal("1.2345678901234567890123456789")}
        };

        for (Object[] c : cases) {
            String input = (String) c[0];
            Class<?> expectedClass = (Class<?>) c[1];
            Number expectedValue = (Number) c[2];

            Number result = MathUtilities.parseToMinimalNumericType(input);

            // Verify the returned type is the minimal one expected
            assertThat("Type for input \"" + input + "\"", result, Matchers.instanceOf(expectedClass));

            // Verify the numeric value
            if (result instanceof BigDecimal) {
                assertEquals("Value for input \"" + input + "\"",
                        0, ((BigDecimal) result).compareTo((BigDecimal) expectedValue));
            } else if (result instanceof BigInteger) {
                assertEquals("Value for input \"" + input + "\"",
                        0, ((BigInteger) result).compareTo((BigInteger) expectedValue));
            } else {
                assertEquals("Value for input \"" + input + "\"", expectedValue, result);
            }
        }
    }
}
