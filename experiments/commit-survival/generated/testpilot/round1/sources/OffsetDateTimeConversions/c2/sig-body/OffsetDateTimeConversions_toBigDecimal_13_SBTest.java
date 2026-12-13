package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toBigDecimal(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,
                12, 30, 45, 123_456_789,
                ZoneOffset.UTC);

        // Act
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(offsetDateTime, converter);
        BigDecimal expected = InstantConversions.toBigDecimal(offsetDateTime.toInstant(), converter);

        // Assert conversion result matches the delegated Instant conversion
        assertEquals("BigDecimal conversion should delegate to InstantConversions", expected, actual);

        // Verify that a non‑OffsetDateTime argument results in a ClassCastException
        try {
            OffsetDateTimeConversions.toBigDecimal("invalid type", converter);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException ignored) {
            // Expected exception
        }
    }
}
