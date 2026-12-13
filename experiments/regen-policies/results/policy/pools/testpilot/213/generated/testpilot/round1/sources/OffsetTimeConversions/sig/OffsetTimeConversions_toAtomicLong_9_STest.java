package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link OffsetTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class OffsetTimeConversions_toAtomicLong_9_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter (not used by the implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Verify conversion of a plain Number (Long)
        Long longValue = 123456789L;
        AtomicLong resultFromLong = OffsetTimeConversions.toAtomicLong(longValue, mockConverter);
        assertNotNull("Result should not be null for Long input", resultFromLong);
        assertEquals("AtomicLong should contain the same value as the Long input",
                longValue.longValue(), resultFromLong.get());

        // 2. Verify conversion of an OffsetTime – expected to be the nanoseconds‑of‑day value
        //    OffsetTime.of(01:02:03.000000004, +00:00) => (1*3600 + 2*60 + 3) seconds = 3723 seconds
        //    nanoseconds = 3723_000_000_000 + 4 = 3_723_000_000_004
        OffsetTime offsetTime = OffsetTime.of(1, 2, 3, 4, ZoneOffset.UTC);
        long expectedNanos = offsetTime.toLocalTime().toNanoOfDay(); // includes the 4 nanoseconds
        AtomicLong resultFromOffsetTime = OffsetTimeConversions.toAtomicLong(offsetTime, mockConverter);
        assertNotNull("Result should not be null for OffsetTime input", resultFromOffsetTime);
        assertEquals("AtomicLong should contain the nanoseconds‑of‑day of the OffsetTime",
                expectedNanos, resultFromOffsetTime.get());
    }
}
