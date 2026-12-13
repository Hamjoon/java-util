package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

public class LocalDateTimeConversions_toBigDecimal_15_SBTest {

    @Test
    public void testToBigDecimal() {
        // Force a deterministic default time‑zone for the conversion
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        // A LocalDateTime with a non‑zero nanosecond component
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5, 123_456_789);

        // Call the method under test
        BigDecimal actual = LocalDateTimeConversions.toBigDecimal(ldt, null);

        // Expected Instant using UTC (the default zone we forced above)
        Instant expectedInstant = ldt.toInstant(ZoneOffset.UTC);

        // Expected BigDecimal: seconds + nanos / 1_000_000_000
        BigDecimal expected = new BigDecimal(expectedInstant.getEpochSecond())
                .add(new BigDecimal(expectedInstant.getNano())
                        .divide(new BigDecimal(1_000_000_000)));

        assertEquals("BigDecimal conversion of LocalDateTime should match the Instant representation",
                expected, actual);
    }
}
