package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toDouble(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDouble_17_STest {

    @Test
    public void testToDouble() {
        // 1. Zero epoch – should convert to 0.0
        OffsetDateTime epoch = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        double zeroResult = OffsetDateTimeConversions.toDouble(epoch, null);
        assertEquals("Epoch conversion should be 0.0", 0.0, zeroResult, 0.0);

        // 2. A known instant with nanosecond precision.
        // 2021‑01‑01T00:00:00.123456789Z  → epoch seconds = 1609459200.123456789
        Instant instant = Instant.ofEpochSecond(1609459200L, 123_456_789L);
        OffsetDateTime odt = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
        double result = OffsetDateTimeConversions.toDouble(odt, null);
        double expected = 1609459200.123456789;
        assertThat("Conversion should preserve fractional seconds",
                result, Matchers.closeTo(expected, 1e-9));
    }
}
