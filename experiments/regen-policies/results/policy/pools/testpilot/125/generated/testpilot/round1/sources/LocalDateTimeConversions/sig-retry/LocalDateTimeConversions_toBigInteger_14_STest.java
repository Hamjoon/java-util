package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.math.BigInteger;

/**
 * Fixed test for {@link LocalDateTimeConversions#toBigInteger(LocalDateTime, Converter)}.
 *
 * The original test passed {@code null} as the {@code Converter} argument, which caused a
 * {@code NullPointerException} because the implementation calls {@code converter.getOptions()}.
 * This version supplies a minimal, functional {@code Converter} instance so the conversion can
 * be exercised safely.
 */
public class LocalDateTimeConversions_toBigInteger_14_STest {

    /**
     * A very small concrete {@code Converter} implementation that satisfies the contract
     * required by {@code LocalDateTimeConversions.toBigInteger}.  The default constructor
     * of {@code Converter} already provides a usable instance (it supplies a default
     * {@code Options} object), so no further overriding is necessary.
     */
    private static final Converter DUMMY_CONVERTER = new Converter();

    @Test
    public void testToBigInteger() {
        // Null input should return null – the converter is still required but its value is ignored.
        assertNull(LocalDateTimeConversions.toBigInteger(null, DUMMY_CONVERTER));

        // A known LocalDateTime – conversion should equal the epoch‑seconds as a BigInteger (UTC)
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 14, 15, 9, 26);
        BigInteger expected = BigInteger.valueOf(ldt.toEpochSecond(ZoneOffset.UTC));
        BigInteger actual = LocalDateTimeConversions.toBigInteger(ldt, DUMMY_CONVERTER);

        assertEquals(
                "Conversion of LocalDateTime to BigInteger did not match expected epoch seconds",
                expected,
                actual
        );
    }
}
