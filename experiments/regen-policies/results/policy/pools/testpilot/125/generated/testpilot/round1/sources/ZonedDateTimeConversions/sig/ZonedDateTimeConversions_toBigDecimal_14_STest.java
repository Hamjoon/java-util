package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known ZonedDateTime (UTC) with nanosecond precision
        ZonedDateTime zdt = ZonedDateTime.of(
                2020, 5, 4,               // year, month, day
                12, 34, 56,               // hour, minute, second
                123_456_789,              // nanosecond
                ZoneId.of("UTC"));        // zone

        // Expected BigDecimal = epoch seconds + nanoseconds / 1_000_000_000
        Instant instant = zdt.toInstant();
        long epochSecond = instant.getEpochSecond();
        int nano = instant.getNano();
        BigDecimal expected = BigDecimal.valueOf(epochSecond)
                                          .add(BigDecimal.valueOf(nano, 9)); // scale 9 = divide by 10^9

        // Mock a Converter – the method does not use it for ZonedDateTime, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the conversion
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, mockConverter);

        // Assert – the conversion matches the expected epoch‑second representation
        assertEquals("Converted BigDecimal does not match expected epoch seconds with nanosecond fraction",
                     expected, actual);

        // Additional sanity check: null input should yield null (method contract in the library)
        assertNull("Conversion of null should return null", ZonedDateTimeConversions.toBigDecimal(null, mockConverter));
    }
}
