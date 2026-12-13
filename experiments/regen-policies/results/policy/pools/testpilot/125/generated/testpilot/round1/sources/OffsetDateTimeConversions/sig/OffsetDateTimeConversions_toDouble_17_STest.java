package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

public class OffsetDateTimeConversions_toDouble_17_STest {

    @Test
    public void testToDouble() {
        // Arrange – a known OffsetDateTime (UTC) with nanosecond precision
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 1, 1,               // year, month, day
                12, 34, 56,               // hour, minute, second
                789_000_000,              // nanosecond part (0.789 seconds)
                ZoneOffset.UTC);         // offset

        // Expected double value: epoch seconds + fractional nanoseconds
        double expected = odt.toInstant().getEpochSecond() + odt.getNano() / 1_000_000_000d;

        // A mock Converter – not used by the current conversion path but required by the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        double actual = OffsetDateTimeConversions.toDouble(odt, mockConverter);

        // Assert – allow a tiny tolerance for floating‑point rounding
        assertEquals("OffsetDateTime should be converted to epoch seconds as double",
                expected, actual, 1e-12);
    }
}
