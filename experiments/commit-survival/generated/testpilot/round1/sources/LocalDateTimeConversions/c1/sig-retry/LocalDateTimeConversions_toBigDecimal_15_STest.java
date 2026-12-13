package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigDecimal_15_STest {

    /**
     * A very small stub of {@link Converter} that simply returns {@code null}
     * for {@link Converter#getOptions()}.  The conversion logic in
     * {@link LocalDateTimeConversions#toBigDecimal(Object, Converter)} only needs a
     * non‑null {@code Converter} instance; it never dereferences the options
     * object for the scenarios covered by this test.
     */
    private static final Converter STUB_CONVERTER = new Converter() {
        @Override
        public Options getOptions() {
            return null;               // No options required for the test
        }
    };

    @Test
    public void testToBigDecimal() {
        // 1. Null source should yield null
        assertNull(LocalDateTimeConversions.toBigDecimal(null, STUB_CONVERTER));

        // 2. Non‑LocalDateTime source should also yield null (method only handles LocalDateTime)
        assertNull(LocalDateTimeConversions.toBigDecimal(Integer.valueOf(42), STUB_CONVERTER));

        // 3. Exact epoch start – should be zero
        LocalDateTime epoch = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
        BigDecimal epochResult = LocalDateTimeConversions.toBigDecimal(epoch, STUB_CONVERTER);
        assertEquals(BigDecimal.ZERO, epochResult);

        // 4. Epoch with nanoseconds – should be represented as a decimal fraction of a second
        LocalDateTime withNanos = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 123_456_789);
        BigDecimal nanosResult = LocalDateTimeConversions.toBigDecimal(withNanos, STUB_CONVERTER);
        BigDecimal expectedNanos = new BigDecimal("0.123456789");
        // Use compareTo to ignore possible differences in scale
        assertEquals(0, expectedNanos.compareTo(nanosResult));

        // 5. A later date/time – verify conversion against manual calculation
        LocalDateTime later = LocalDateTime.of(2020, 5, 15, 12, 30, 45, 500_000_000);
        // epoch seconds for the above date (UTC) + 0.5 seconds
        long epochSeconds = later.toEpochSecond(ZoneOffset.UTC);
        BigDecimal manual = new BigDecimal(epochSeconds).add(new BigDecimal("0.5"));
        BigDecimal laterResult = LocalDateTimeConversions.toBigDecimal(later, STUB_CONVERTER);
        assertEquals(0, manual.compareTo(laterResult));
    }
}
