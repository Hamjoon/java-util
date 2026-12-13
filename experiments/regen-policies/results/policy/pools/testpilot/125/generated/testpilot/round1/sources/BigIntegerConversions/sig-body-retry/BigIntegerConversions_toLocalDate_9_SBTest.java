package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Tests for {@link BigIntegerConversions#toLocalDate(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDate_9_SBTest {

    @Test
    public void testToLocalDate() {
        // Create a real Converter instance (the method under test only needs a non‑null
        // Converter to obtain the default Options; the default constructor provides that).
        Converter converter = new Converter();

        // Test a set of epoch‑millisecond values and verify that the conversion
        // yields the same LocalDate that the JDK would produce when interpreting
        // the value as an instant in the system default time‑zone.
        BigInteger[] testValues = new BigInteger[] {
                BigInteger.valueOf(0L),                     // 1970‑01‑01
                BigInteger.valueOf(86_400_000L),            // 1970‑01‑02 (one day)
                BigInteger.valueOf(1_609_459_200_000L),     // 2020‑12‑01
                BigInteger.valueOf(1_622_505_600_000L)      // 2021‑06‑01
        };

        for (BigInteger epochMillis : testValues) {
            LocalDate expected = Instant.ofEpochMilli(epochMillis.longValue())
                                         .atZone(ZoneId.systemDefault())
                                         .toLocalDate();

            LocalDate actual = BigIntegerConversions.toLocalDate(epochMillis, converter);

            assertEquals("Conversion failed for epoch millis: " + epochMillis, expected, actual);
        }
    }
}
