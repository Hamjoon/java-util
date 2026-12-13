package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.math.BigDecimal;

public class ZonedDateTimeConversions_toBigDecimal_14_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known ZonedDateTime in UTC with nanosecond precision
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56,                // hour, minute, second
                123_456_789,               // nanosecond
                ZoneId.of("UTC"));         // zone

        // Expected BigDecimal derived from the underlying Instant
        Instant instant = zdt.toInstant(); // same moment in UTC
        BigDecimal expected = new BigDecimal(instant.getEpochSecond())
                .add(new BigDecimal(instant.getNano())
                        .divide(BigDecimal.valueOf(1_000_000_000)));

        // Act: invoke the method under test (converter argument not needed for ZonedDateTime)
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, null);

        // Assert: the conversion yields the exact expected value
        assertEquals("BigDecimal conversion of ZonedDateTime is incorrect", expected, actual);
    }
}
