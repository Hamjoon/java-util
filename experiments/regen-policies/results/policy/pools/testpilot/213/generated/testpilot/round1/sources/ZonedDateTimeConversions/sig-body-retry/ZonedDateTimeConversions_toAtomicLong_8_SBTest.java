package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ZonedDateTimeConversions#toAtomicLong(ZonedDateTime, Converter)}.
 * The original test expected a hard‑coded epoch‑millis value that did not match the
 * actual conversion performed by the method (the method uses the {@link Converter}
 * to obtain a {@link Long} value).  This version computes the expected value
 * dynamically from the supplied {@link ZonedDateTime} and configures the mock
 * {@link Converter} to return that value, making the test deterministic and
 * independent of the host time‑zone.
 */
public class ZonedDateTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a ZonedDateTime in UTC and a mock Converter that returns the
        // correct epoch‑millis for that ZonedDateTime.
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 20, 12, 34, 56, 0, ZoneId.of("UTC"));
        long expectedEpochMillis = zdt.toInstant().toEpochMilli();

        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq(zdt), Mockito.eq(Long.class)))
               .thenReturn(expectedEpochMillis);

        // Act: invoke the method under test.
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(zdt, converter);

        // Assert: the AtomicLong is not null and contains the expected epoch‑millis.
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value returned by the converter",
                     expectedEpochMillis, result.get());

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(converter, Mockito.times(1)).convert(zdt, Long.class);
    }
}
