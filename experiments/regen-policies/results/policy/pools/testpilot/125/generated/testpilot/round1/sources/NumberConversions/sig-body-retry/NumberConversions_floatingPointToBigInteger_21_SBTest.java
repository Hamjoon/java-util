package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link NumberConversions#floatingPointToBigInteger(Object, Converter)}.
 *
 * The original test failed because {@code floatingPointToBigInteger} casts the first argument
 * to {@code Number} before attempting any conversion via the supplied {@code Converter}.
 * Passing a {@code String} therefore caused a {@code ClassCastException}.
 *
 * The test has been corrected to only pass {@code Number} instances to the method.
 * The mock {@code Converter} is retained to demonstrate that the method still works
 * when a non‑null converter is supplied, even though it is not used for the conversion
 * in this particular code path.
 */
public class NumberConversions_floatingPointToBigInteger_21_SBTest {

    @Test
    public void testFloatingPointToBigInteger() {
        // Positive double – should be floored
        assertEquals(new BigInteger("123"),
                NumberConversions.floatingPointToBigInteger(123.456, null));

        // Negative double – should be ceiled
        assertEquals(new BigInteger("-123"),
                NumberConversions.floatingPointToBigInteger(-123.456, null));

        // Positive whole number – unchanged
        assertEquals(new BigInteger("789"),
                NumberConversions.floatingPointToBigInteger(789.0, null));

        // Negative whole number – unchanged
        assertEquals(new BigInteger("-789"),
                NumberConversions.floatingPointToBigInteger(-789.0, null));

        // Float value – should be treated like a double and floored
        assertEquals(new BigInteger("42"),
                NumberConversions.floatingPointToBigInteger(42.9f, null));

        // Demonstrate that a non‑null Converter does not break the conversion.
        // The method will still treat the first argument as a Number, so we pass a Double.
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock is not actually invoked, but we set up an expectation for completeness.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Double.class))).thenReturn(100.9);
        assertEquals(new BigInteger("100"),
                NumberConversions.floatingPointToBigInteger(100.9, mockConverter));
    }
}
