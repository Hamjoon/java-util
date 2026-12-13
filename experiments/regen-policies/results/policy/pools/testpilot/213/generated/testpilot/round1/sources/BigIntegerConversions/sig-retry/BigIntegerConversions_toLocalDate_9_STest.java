package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.LocalDate;

/**
 * Fixed test for {@link BigIntegerConversions#toLocalDate(BigInteger, Converter)}.
 * The original test used a Mockito mock of {@code Converter}, but the
 * {@code Converter} class does not expose a {@code convertIfNecessary} method
 * that matches the mock signature, causing a compilation error.
 *
 * This version uses a real {@code Converter} instance (no special behaviour
 * is required for the conversion) and removes the unnecessary Mockito
 * dependency.
 */
public class BigIntegerConversions_toLocalDate_9_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – a real Converter instance (the conversion logic does not
        // depend on any special behaviour of the converter for BigInteger → LocalDate)
        Converter converter = new Converter();

        // Act & Assert – zero (epoch day 0) → 1970‑01‑01
        LocalDate epoch = BigIntegerConversions.toLocalDate(BigInteger.ZERO, converter);
        assertEquals(LocalDate.of(1970, 1, 1), epoch);

        // Act & Assert – positive epoch day (10) → 1970‑01‑11
        LocalDate plusTen = BigIntegerConversions.toLocalDate(BigInteger.valueOf(10), converter);
        assertEquals(LocalDate.ofEpochDay(10), plusTen);

        // Act & Assert – negative epoch day (‑5) → 1969‑12‑27
        LocalDate minusFive = BigIntegerConversions.toLocalDate(BigInteger.valueOf(-5), converter);
        assertEquals(LocalDate.ofEpochDay(-5), minusFive);
    }
}
