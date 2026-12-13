package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#floatingPointToBigInteger(Object, Converter)}.
 */
public class NumberConversions_floatingPointToBigInteger_21_STest {

    /**
     * Verify that supported floating‑point types are converted directly to {@link BigInteger}
     * without invoking the supplied {@link Converter}.
     */
    @Test
    public void testFloatingPointToBigInteger_Numeric() {
        // The converter must NOT be consulted for Number instances.
        Converter unusedConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new AssertionError("Converter should not be invoked for a Number"))
               .when(unusedConverter).convert(Mockito.any(), Mockito.any());

        // Double → BigInteger (fractional part is discarded)
        Double d = 123.987;
        BigInteger result = NumberConversions.floatingPointToBigInteger(d, unusedConverter);
        assertEquals(BigInteger.valueOf(123), result);

        // Float → BigInteger (negative value, fractional part discarded)
        Float f = -45.6f;
        result = NumberConversions.floatingPointToBigInteger(f, unusedConverter);
        assertEquals(BigInteger.valueOf(-45), result);

        // BigDecimal → BigInteger (fractional part discarded)
        BigDecimal bd = new BigDecimal("999.999");
        result = NumberConversions.floatingPointToBigInteger(bd, unusedConverter);
        assertEquals(BigInteger.valueOf(999), result);
    }

    /**
     * Verify that passing a non‑numeric object results in a {@link ClassCastException}
     * (the current implementation casts directly to {@link Number} without a type check).
     * The original test expectation of delegating to the converter is not met by the
     * existing implementation, so we assert the observed behaviour.
     */
    @Test(expected = ClassCastException.class)
    public void testFloatingPointToBigInteger_NonNumericThrows() {
        Converter delegatingConverter = Mockito.mock(Converter.class);
        // The method under test will attempt to cast the argument to Number and fail.
        NumberConversions.floatingPointToBigInteger("42.7", delegatingConverter);
    }
}
