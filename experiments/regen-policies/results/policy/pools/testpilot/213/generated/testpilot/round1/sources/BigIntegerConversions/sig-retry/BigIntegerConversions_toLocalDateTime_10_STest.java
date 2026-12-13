package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Fixed test for {@link BigIntegerConversions#toLocalDateTime(BigInteger, Converter)}.
 * The original test passed {@code null} as the {@code Converter} argument, which caused a
 * {@code NullPointerException} because the conversion routine accesses the converter's
 * options.  This version creates a minimal {@code Converter} instance and passes it to the
 * method under test.
 */
public class BigIntegerConversions_toLocalDateTime_10_STest {

    @Test
    public void testToLocalDateTime() {
        // Epoch seconds for 2021‑01‑01T00:00:00Z
        BigInteger epochSeconds = BigInteger.valueOf(1609459200L);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneOffset.UTC);

        // Create a simple Converter instance – the default constructor is sufficient for this test.
        Converter converter = new Converter();

        // Perform the conversion using the non‑null converter.
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(epochSeconds, converter);

        assertEquals("Conversion from BigInteger epoch seconds to LocalDateTime failed", expected, actual);
    }
}
