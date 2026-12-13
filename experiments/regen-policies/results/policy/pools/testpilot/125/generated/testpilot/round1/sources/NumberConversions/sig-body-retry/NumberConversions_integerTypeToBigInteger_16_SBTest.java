package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for NumberConversions.integerTypeToBigInteger(Object, Converter)
 *
 * The original test attempted to pass a non‑Number source together with a mock
 * Converter.  The implementation of {@code integerTypeToBigInteger} casts the
 * source to {@code Number} before it checks the Converter, which results in a
 * {@code ClassCastException}.  The test is therefore limited to the supported
 * use‑case: the source must be a {@code Number}.  The test now verifies that
 * the method correctly converts the standard integer types to {@code BigInteger}
 * and that a {@code null} Converter is handled without error.
 */
public class NumberConversions_integerTypeToBigInteger_16_SBTest {

    @Test
    public void testIntegerTypeToBigInteger() {
        // 1. Direct conversion of standard integer types (no Converter needed)
        Object[] integerValues = {
                (byte) 7,
                (short) 123,
                456,                // int
                789L                // long
        };

        for (Object val : integerValues) {
            BigInteger expected = BigInteger.valueOf(((Number) val).longValue());
            BigInteger actual = NumberConversions.integerTypeToBigInteger(val, null);
            assertThat("Conversion of " + val.getClass().getSimpleName(),
                    actual, is(equalTo(expected)));
        }

        // 2. Conversion when a Converter is supplied but the source is already a Number.
        //    The method should ignore the Converter because the source is a Number.
        //    This verifies that providing a non‑null Converter does not break the
        //    normal conversion path.
        Object numericSource = Integer.valueOf(55);
        // No need to mock a Converter – we can pass a dummy that would throw if used.
        Converter dummyConverter = new Converter() {
            @Override
            public <T> T convert(Object source, Class<T> targetClass) {
                fail("Converter should not be invoked when source is a Number");
                return null; // unreachable
            }
        };

        BigInteger expected = BigInteger.valueOf(55L);
        BigInteger actual = NumberConversions.integerTypeToBigInteger(numericSource, dummyConverter);
        assertThat("Conversion with a dummy Converter should still yield the correct value",
                actual, is(equalTo(expected)));
    }
}
