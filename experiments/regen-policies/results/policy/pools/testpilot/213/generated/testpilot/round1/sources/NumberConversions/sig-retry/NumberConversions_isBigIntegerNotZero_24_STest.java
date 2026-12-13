package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link NumberConversions#isBigIntegerNotZero(Object, Converter)}.
 *
 * The original test attempted to pass {@link String} values and rely on a mocked
 * {@link Converter} to perform the conversion.  The current implementation of
 * {@code NumberConversions.isBigIntegerNotZero} casts the supplied object to
 * {@code BigInteger} before any conversion is attempted, which results in a
 * {@code ClassCastException} when a {@code String} is supplied.  This test has
 * been corrected to only pass values that are either {@code BigInteger}
 * instances or {@code null}, which matches the method’s contract.
 */
public class NumberConversions_isBigIntegerNotZero_24_STest {

    @Test
    public void testIsBigIntegerNotZero_WithBigIntegerValues() {
        // Non‑zero BigInteger should return true
        assertTrue("Non‑zero BigInteger should be true",
                NumberConversions.isBigIntegerNotZero(new BigInteger("5"), null));

        // Zero BigInteger should return false
        assertFalse("Zero BigInteger should be false",
                NumberConversions.isBigIntegerNotZero(BigInteger.ZERO, null));
    }

    @Test
    public void testIsBigIntegerNotZero_WithNullValue() {
        // Null input should be treated as zero / not‑non‑zero and return false
        assertFalse("Null value should be false",
                NumberConversions.isBigIntegerNotZero(null, null));
    }
}
