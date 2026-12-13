package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link LocalDateTimeConversions#toDouble(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – a fixed instant and the corresponding LocalDateTime in UTC
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789L);
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);

        // Use the real Converter implementation provided by the library.
        // The Converter constructor requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Act – convert the LocalDateTime to a double via the method under test
        double actual = LocalDateTimeConversions.toDouble(ldt, converter);

        // Expected – the double representation of the same instant obtained via InstantConversions
        double expected = InstantConversions.toDouble(instant, converter);

        // Assert – the two double values must be exactly equal
        assertEquals(
                "The double value produced from LocalDateTime must match the one from the original Instant",
                expected,
                actual,
                0.0
        );
    }
}
