package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigDecimal_15_STest {

    @Test
    public void testToBigDecimal() {
        // 1. Null source should yield null
        assertNull(LocalDateTimeConversions.toBigDecimal(null, null));

        // 2. Non‑LocalDateTime source should also yield null (method only handles LocalDateTime)
        assertNull(LocalDateTimeConversions.toBigDecimal(Integer.valueOf(42), null));

        // 3. Exact epoch start – should be zero
        LocalDateTime epoch = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
        BigDecimal epochResult = LocalDateTimeConversions.toBigDecimal(epoch, null);
        assertEquals(BigDecimal.ZERO, epochResult);

        // 4. Epoch with nanoseconds – should be represented as a decimal fraction of a second
        LocalDateTime withNanos = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 123_456_789);
        BigDecimal nanosResult = LocalDateTimeConversions.toBigDecimal(withNanos, null);
        BigDecimal expectedNanos = new BigDecimal("0.123456789");
        // Use compareTo to ignore possible differences in scale
        assertEquals(0, expectedNanos.compareTo(nanosResult));

        // 5. A later date/time – verify conversion against manual calculation
        LocalDateTime later = LocalDateTime.of(2020, 5, 15, 12, 30, 45, 500_000_000);
        // epoch seconds for the above date (UTC) + 0.5 seconds
        long epochSeconds = later.toEpochSecond(java.time.ZoneOffset.UTC);
        BigDecimal manual = new BigDecimal(epochSeconds).add(new BigDecimal("0.5"));
        BigDecimal laterResult = LocalDateTimeConversions.toBigDecimal(later, null);
        assertEquals(0, manual.compareTo(laterResult));
    }
}
