package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link LocalDateTimeConversions#toDouble(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // 1970‑01‑01T00:00:00Z → epoch seconds = 0
        LocalDateTime epoch = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
        double resultEpoch = LocalDateTimeConversions.toDouble(epoch, null);
        assertEquals(0.0, resultEpoch, 0.0);

        // 1970‑01‑01T00:00:01Z → epoch seconds = 1
        LocalDateTime oneSecond = LocalDateTime.of(1970, 1, 1, 0, 0, 1, 0);
        double resultOneSecond = LocalDateTimeConversions.toDouble(oneSecond, null);
        assertEquals(1.0, resultOneSecond, 0.0);

        // 1970‑01‑01T00:00:00.123456789Z → epoch seconds with fractional part
        LocalDateTime withNanos = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 123_456_789);
        double resultWithNanos = LocalDateTimeConversions.toDouble(withNanos, null);
        double expected = withNanos.atZone(ZoneOffset.UTC).toInstant().getEpochSecond()
                + withNanos.getNano() / 1_000_000_000d;
        assertEquals(expected, resultWithNanos, 1e-12);
    }
}
