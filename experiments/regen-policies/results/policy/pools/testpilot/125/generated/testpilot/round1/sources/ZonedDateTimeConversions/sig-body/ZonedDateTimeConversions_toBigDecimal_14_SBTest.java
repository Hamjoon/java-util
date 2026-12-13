package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toBigDecimal_14_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known ZonedDateTime in UTC with nanosecond precision
        ZonedDateTime zdt = ZonedDateTime.of(
                2020, 5, 4,               // year, month, day
                12, 34, 56,               // hour, minute, second
                123_456_789,              // nanosecond
                ZoneId.of("UTC"));        // zone

        // The Converter argument is not used by the current implementation,
        // but the method signature requires it – we can safely mock it.
        Converter converter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, converter);

        // Assert – compute the expected BigDecimal using the same logic that
        // InstantConversions.toBigDecimal is expected to use:
        //   epoch seconds + (nanoseconds / 1_000_000_000)
        Instant instant = zdt.toInstant();
        BigDecimal expected = new BigDecimal(instant.getEpochSecond())
                .add(new BigDecimal(instant.getNano())
                        .divide(BigDecimal.valueOf(1_000_000_000), MathContext.DECIMAL128));

        // The conversion should be exact; compare using compareTo to avoid scale differences.
        assertNotNull("Resulting BigDecimal must not be null", actual);
        assertEquals("Converted BigDecimal does not match expected value",
                0, expected.compareTo(actual));
    }
}
