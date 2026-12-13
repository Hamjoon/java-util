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
 */
public class MathUtilities_parseToMinimalNumericType_9_STest {

    @Test
    public void testParseToMinimalNumericType() {
        Object[][] cases = {
                // integer values that fit in Integer
                {"0", Integer.class, 0},
                {"123", Integer.class, 123},
                {"-456", Integer.class, -456},
                {"2147483647", Integer.class, Integer.MAX_VALUE},

                // integer values that require Long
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
