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

        // Mock the Converter and its options
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // The conversion utility may also ask the Converter to convert a value to ZoneId
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZoneId.class)))
               .thenReturn(ZoneId.of("UTC"));

        ZonedDateTime resultFromDouble = DoubleConversions.toZonedDateTime(epochMillis, mockConverter);
        ZonedDateTime expectedFromDouble = ZonedDateTime.ofInstant(
                Instant.ofEpochMilli(epochMillis.longValue()), ZoneId.of("UTC"));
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
        // For the Double case the method should have called:
        //   - getOptions() to obtain the default ZoneId
        //   - convert(..., ZoneId.class) to resolve a ZoneId if needed
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(ZoneId.class));

        // No further interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
