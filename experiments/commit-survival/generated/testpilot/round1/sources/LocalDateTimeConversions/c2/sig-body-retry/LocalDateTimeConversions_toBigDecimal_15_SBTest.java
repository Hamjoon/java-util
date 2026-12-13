package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link LocalDateTimeConversions#toBigDecimal(Object, Converter)}.
 *
 * The original test passed an {@link Instant} to {@code LocalDateTimeConversions.toBigDecimal},
 * which caused a {@code ClassCastException} because the method expects a {@link LocalDateTime}.
 * The test now:
 *   1. Creates an {@code Instant} as the source moment.
 *   2. Converts that {@code Instant} to a {@code LocalDateTime} in UTC.
 *   3. Uses {@link InstantConversions#toBigDecimal} to obtain the expected {@code BigDecimal}
 *      representation of the same moment.
 *   4. Calls {@link LocalDateTimeConversions#toBigDecimal} with the {@code LocalDateTime}
 *      and asserts that the result matches the expected value.
 */
public class LocalDateTimeConversions_toBigDecimal_15_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: an Instant that represents the point in time we want to test.
        Instant instant = Instant.parse("2023-01-02T03:04:05.123456789Z");

        // Convert the Instant to a LocalDateTime in UTC (the same instant in the default zone).
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);

        // A mock Converter – required by the API but not used by the conversion logic.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected result using the lower‑level InstantConversions implementation.
        BigDecimal expected = InstantConversions.toBigDecimal(instant, mockConverter);

        // Act: invoke the method under test with a LocalDateTime.
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(localDateTime, mockConverter);

        // Assert: the result must match the expected value.
        assertEquals(expected, actual);
    }
}
