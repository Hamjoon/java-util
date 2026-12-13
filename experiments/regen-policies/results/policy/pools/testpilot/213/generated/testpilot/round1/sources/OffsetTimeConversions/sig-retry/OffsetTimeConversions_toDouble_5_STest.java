package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.closeTo;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetTimeConversions#toDouble(Object, Converter)}.
 */
public class OffsetTimeConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // Arrange – create a mock Converter (the implementation does not use it,
        // but the method signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣  OffsetTime at midnight UTC → expected double = 0.0 seconds
        OffsetTime utcMidnight = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        double resultMidnight = OffsetTimeConversions.toDouble(utcMidnight, mockConverter);
        assertThat("Midnight UTC should convert to 0.0 seconds", resultMidnight, closeTo(0.0, 1e-9));

        // 2️⃣  OffsetTime 12:34:56.789 with +02:00 offset.
        //    The conversion is defined as the number of seconds (including fractional part)
        //    since 00:00 UTC of the same day.
        OffsetTime offsetTime = OffsetTime.of(12, 34, 56, 789_000_000, ZoneOffset.ofHours(2));
        // Compute expected value manually:
        //   Local seconds = 12*3600 + 34*60 + 56 = 45296
        //   Fractional part = 0.789
        //   UTC seconds = local seconds - offset seconds (2*3600 = 7200)
        //   => 45296 - 7200 = 38096
        //   Add fractional part → 38096.789
        double expected = 38096.789;
        double actual = OffsetTimeConversions.toDouble(offsetTime, mockConverter);
        assertThat("OffsetTime with +02:00 offset should convert to correct UTC seconds",
                actual, closeTo(expected, 1e-9));

        // 3️⃣  OffsetTime 23:00 with -03:00 offset (i.e., 02:00 UTC next day).
        //    The current implementation does **not** wrap the value into the 0‑86400 range,
        //    so the expected result is the raw UTC seconds (93600.0).
        OffsetTime wrapAround = OffsetTime.of(23, 0, 0, 0, ZoneOffset.ofHours(-3));
        // Local seconds = 23*3600 = 82800
        // Offset seconds = -3*3600 = -10800  (subtracting a negative adds)
        // UTC seconds = 82800 - (-10800) = 93600
        double expectedWrap = 93600.0;
        double actualWrap = OffsetTimeConversions.toDouble(wrapAround, mockConverter);
        assertThat("OffsetTime that crosses midnight should return the raw UTC seconds value",
                actualWrap, closeTo(expectedWrap, 1e-9));
    }
}
