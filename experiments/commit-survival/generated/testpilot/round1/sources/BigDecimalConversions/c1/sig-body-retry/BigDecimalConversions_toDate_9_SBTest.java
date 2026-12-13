package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link BigDecimalConversions#toDate(Object, Converter)}.
 *
 * The original test attempted to pass an {@link Instant} directly, which caused a
 * {@code ClassCastException} because {@code BigDecimalConversions.toDate} expects a
 * {@link java.math.BigDecimal} (or a type that can be coerced to one).  This fixed test
 * supplies a {@code BigDecimal} that represents the same epoch‑millisecond value as the
 * {@code Instant} and verifies that the conversion yields the equivalent {@link Date}.
 */
public class BigDecimalConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // Arrange: an Instant that we will convert to a BigDecimal representing epoch milliseconds
        Instant instant = Instant.now();
        BigDecimal epochMillis = BigDecimal.valueOf(instant.toEpochMilli());
        Date expected = Date.from(instant);

        // Act: invoke the static conversion method. The Converter argument is not used for
        // a BigDecimal, so we can safely pass {@code null}.
        Date actual = BigDecimalConversions.toDate(epochMillis, null);

        // Assert: the returned Date must be equal to the expected one.
        assertEquals("The Date produced from a BigDecimal epoch‑millis should match Date.from(instant)",
                     expected, actual);
    }
}
