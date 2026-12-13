package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DoubleConversions#toZonedDateTime(Object, Converter)}.
 */
public class DoubleConversions_toZonedDateTime_8_STest {

    @Test
    public void testToZonedDateTime() {
        // ------------------------------------------------------------
        // 1. Convert a Double representing epoch milliseconds to ZonedDateTime
        // ------------------------------------------------------------
        Double epochMillis = 1609459200123.0; // 2021‑01‑01T00:00:00.123Z
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion utility asks the Converter for a ZoneId when it needs to apply a zone.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZoneId.class)))
               .thenReturn(ZoneId.of("UTC"));

        ZonedDateTime resultFromDouble = DoubleConversions.toZonedDateTime(epochMillis, mockConverter);
        ZonedDateTime expectedFromDouble = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis.longValue()), ZoneId.of("UTC"));
        assertEquals("ZonedDateTime created from Double epoch millis should match expected UTC value",
                     expectedFromDouble, resultFromDouble);

        // ------------------------------------------------------------
        // 2. Pass an existing ZonedDateTime – the method should return it unchanged
        // ------------------------------------------------------------
        ZonedDateTime original = ZonedDateTime.now(ZoneId.of("America/New_York"));
        ZonedDateTime resultFromZdt = DoubleConversions.toZonedDateTime(original, mockConverter);
        // The returned instance may be the same or equal; we assert equality.
        assertEquals("When a ZonedDateTime is supplied it should be returned unchanged",
                     original, resultFromZdt);

        // ------------------------------------------------------------
        // 3. Verify that the mock Converter was consulted exactly once for the Double case
        // ------------------------------------------------------------
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(ZoneId.class));
        // No interaction should have occurred for the ZonedDateTime case
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
