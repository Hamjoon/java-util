package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.LocalDateTime;

/**
 * Test that {@link LocalDateTimeConversions#toBigInteger(LocalDateTime, Converter)} correctly
 * converts a {@link LocalDateTime} to a {@link BigInteger} representing the number of
 * nanoseconds since the epoch.
 */
public class LocalDateTimeConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // 2020‑01‑02T03:04:05.123456789 → epoch seconds = 1 577 934 245, nanos = 123 456 789
        // Expected nanoseconds since epoch = 1 577 934 245 000 000 000 + 123 456 789
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5, 123456789);

        // The conversion method requires a non‑null Converter instance.
        Converter converter = new Converter();

        BigInteger result = LocalDateTimeConversions.toBigInteger(ldt, converter);
        BigInteger expected = new BigInteger("1577934245123456789");

        assertEquals("Conversion of LocalDateTime to BigInteger failed", expected, result);
    }
}
