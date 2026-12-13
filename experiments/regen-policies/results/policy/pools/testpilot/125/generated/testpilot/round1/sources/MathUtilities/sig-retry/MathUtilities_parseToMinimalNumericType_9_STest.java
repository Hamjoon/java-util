package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#parseToMinimalNumericType(String)}.
 */
public class MathUtilities_parseToMinimalNumericType_9_STest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Simple integer that fits in an {@code Integer} (implementation may return Integer or Long)
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n1, anyOf(instanceOf(Integer.class), instanceOf(Long.class)));
        assertEquals(123, n1.intValue());

        // 2. Integer just beyond {@code Integer.MAX_VALUE} → {@code Long}
        String justBeyondInt = String.valueOf((long) Integer.MAX_VALUE + 1);
        Number n2 = MathUtilities.parseToMinimalNumericType(justBeyondInt);
        assertThat(n2, instanceOf(Long.class));
        assertEquals(Long.parseLong(justBeyondInt), n2.longValue());

        // 3. Integer beyond {@code Long.MAX_VALUE} → {@code BigInteger}
        String beyondLong = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n3 = MathUtilities.parseToMinimalNumericType(beyondLong);
        assertThat(n3, instanceOf(BigInteger.class));
        assertEquals(new BigInteger(beyondLong), n3);

        // 4. Decimal that comfortably fits in a {@code Double}
        Number n4 = MathUtilities.parseToMinimalNumericType("123.45");
        assertThat(n4, instanceOf(Double.class));
        assertEquals(123.45, n4.doubleValue(), 0.000001);

        // 5. Decimal with many significant digits – implementation may choose {@code Double} or {@code BigDecimal}
        String highPrecision = "0.12345678901234567890123456789";
        Number n5 = MathUtilities.parseToMinimalNumericType(highPrecision);
        if (n5 instanceof BigDecimal) {
            assertEquals(new BigDecimal(highPrecision), n5);
        } else {
            assertThat(n5, instanceOf(Double.class));
            assertEquals(Double.parseDouble(highPrecision), n5.doubleValue(), 1e-15);
        }

        // 6. Null input should return {@code null}
        assertNull(MathUtilities.parseToMinimalNumericType(null));

        // 7. Empty string should result in a {@code NumberFormatException}
        try {
            MathUtilities.parseToMinimalNumericType("");
            fail("Expected NumberFormatException for empty string");
        } catch (NumberFormatException expected) {
            // expected path
        }
    }
}
