package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toBigDecimal(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter that must never be invoked for ZonedDateTime handling
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should yield null without touching the converter
        assertNull(ZonedDateTimeConversions.toBigDecimal(null, mockConverter));
        Mockito.verifyZeroInteractions(mockConverter);

        // Arrange – a known ZonedDateTime (UTC) with nanosecond precision
        ZonedDateTime zdt = ZonedDateTime.of(
                2020, 1, 2,               // year, month, day
                3, 4, 5,                  // hour, minute, second
                123_456_789,              // nanosecond
                ZoneOffset.UTC);         // zone

        // Expected BigDecimal: epoch seconds + fractional seconds from nanos
        // 2020‑01‑02T03:04:05Z = 1 577 934 245 seconds since epoch
        // Fractional part = 123 456 789 / 1 000 000 000 = 0.123456789
        BigDecimal expected = new BigDecimal("1577934245.123456789");

        // Act – perform the conversion
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, mockConverter);

        // Assert – the conversion matches the expected precise value
        assertEquals(expected, actual);

        // Verify the mock converter was never used (ZonedDateTime handling is internal)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
