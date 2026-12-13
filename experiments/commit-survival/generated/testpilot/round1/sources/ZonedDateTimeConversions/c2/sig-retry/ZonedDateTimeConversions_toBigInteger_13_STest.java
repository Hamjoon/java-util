package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.math.BigInteger;

/**
 * Tests for {@link ZonedDateTimeConversions#toBigInteger(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toBigInteger_13_STest {

    /**
     * The current implementation of {@code ZonedDateTimeConversions.toBigInteger}
     * does not accept a {@code null} source value and throws a {@link NullPointerException}.
     * This test verifies that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullSource_ThrowsNPE() {
        // Passing a null source should result in a NPE according to the current implementation.
        ZonedDateTimeConversions.toBigInteger(null, null);
    }

    /**
     * Verify that a valid {@link ZonedDateTime} is correctly converted to a {@link BigInteger}
     * representing the epoch seconds of the underlying {@link java.time.Instant}.
     */
    @Test
    public void testToBigInteger_ValidZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 4, 12, 34, 56, 0, ZoneId.of("UTC"));
        BigInteger expected = BigInteger.valueOf(zdt.toInstant().getEpochSecond());

        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, null);

        assertNotNull("Result should not be null for a valid ZonedDateTime", actual);
        assertEquals("ZonedDateTime should be converted to epoch seconds as BigInteger", expected, actual);
    }
}
