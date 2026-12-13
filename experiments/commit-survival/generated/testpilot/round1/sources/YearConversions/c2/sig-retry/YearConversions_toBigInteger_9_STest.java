package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import java.math.BigInteger;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link YearConversions#toBigInteger(Object, Converter)}.
 *
 * The current implementation of {@code YearConversions.toBigInteger} only supports
 * conversion from a {@link Year} instance. Supplying any other type results in a
 * {@link ClassCastException}. This test class verifies the correct conversion for
 * a {@code Year} and confirms that an inappropriate source type triggers the expected
 * exception.
 */
public class YearConversions_toBigInteger_9_STest {

    /**
     * Verify that a {@link Year} is correctly converted to a {@link BigInteger}
     * representing the same numeric year value.
     */
    @Test
    public void testToBigIntegerFromYear() {
        Year year = Year.of(2021);
        BigInteger result = YearConversions.toBigInteger(year, null);
        assertEquals("Year should be converted to its numeric value as BigInteger",
                BigInteger.valueOf(2021L), result);
    }

    /**
     * Verify that passing a non‑{@code Year} source without a suitable fallback
     * converter results in a {@link ClassCastException}. This matches the
     * behaviour of the current {@code YearConversions} implementation.
     */
    @Test(expected = ClassCastException.class)
    public void testToBigIntegerFromNonYearThrows() {
        // The method is expected to attempt a cast to Year and therefore throw
        // a ClassCastException for a String argument.
        YearConversions.toBigInteger("not-a-year", null);
    }
}
