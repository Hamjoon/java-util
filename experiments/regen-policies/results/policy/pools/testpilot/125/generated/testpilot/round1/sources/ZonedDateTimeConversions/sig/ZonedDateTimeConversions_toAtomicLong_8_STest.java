package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link ZonedDateTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toAtomicLong_8_STest {

    @Test
    public void testToAtomicLong() {
        // ----- Scenario 1: Convert a ZonedDateTime to AtomicLong (epoch milliseconds) -----
        long expectedMillis = 1_617_283_945_123L; // a fixed epoch‑millis value
        Instant instant = Instant.ofEpochMilli(expectedMillis);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));

        // The Converter is not needed for this conversion, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Ensure the mock is not called – the conversion should be performed directly.
        Mockito.verifyZeroInteractions(mockConverter);

        AtomicLong resultFromZdt = ZonedDateTimeConversions.toAtomicLong(zdt, mockConverter);
        assertNotNull("Resulting AtomicLong should not be null", resultFromZdt);
        assertEquals("AtomicLong value should match the epoch milliseconds of the ZonedDateTime",
                expectedMillis, resultFromZdt.get());

        // ----- Scenario 2: Convert a plain Number (Long) to AtomicLong -----
        Long sourceLong = 9_876_543_210L;
        AtomicLong resultFromLong = ZonedDateTimeConversions.toAtomicLong(sourceLong, mockConverter);
        assertNotNull("Resulting AtomicLong should not be null when source is a Number", resultFromLong);
        assertEquals("AtomicLong value should equal the supplied Long value",
                sourceLong.longValue(), resultFromLong.get());

        // Verify that the mock converter was never invoked in either scenario.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
