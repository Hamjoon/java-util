package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Collections;

/**
 * Tests for {@link BigDecimalConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigDecimalConversions_toZonedDateTime_8_STest {

    @Test
    public void testToZonedDateTime() {
        // -----------------------------------------------------------------
        // 1. Numeric conversion – a BigDecimal representing epoch seconds.
        // -----------------------------------------------------------------
        // Create a mock Converter that will be passed to the method.
        // The method may call converter.getOptions(), so we stub it to
        // return an empty map to avoid NPE.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        BigDecimal epochSeconds = new BigDecimal("1622548800"); // 2021‑06‑01T12:00:00Z
        ZonedDateTime expectedFromNumber = ZonedDateTime.ofInstant(
                Instant.ofEpochSecond(epochSeconds.longValue()), ZoneOffset.UTC);

        ZonedDateTime actualFromNumber = BigDecimalConversions.toZonedDateTime(epochSeconds, mockConverter);
        assertEquals("Conversion from BigDecimal (epoch seconds) should yield the correct ZonedDateTime",
                expectedFromNumber, actualFromNumber);

        // -----------------------------------------------------------------
        // 2. Delegation – a non‑numeric value should be handed to the Converter.
        // -----------------------------------------------------------------
        String isoString = "2021-06-01T12:00:00+02:00";
        ZonedDateTime expectedFromString = ZonedDateTime.parse(isoString);

        // Configure the mock to return the expected ZonedDateTime when asked.
        Mockito.when(mockConverter.convert(isoString, ZonedDateTime.class)).thenReturn(expectedFromString);

        ZonedDateTime actualFromString = BigDecimalConversions.toZonedDateTime(isoString, mockConverter);
        assertEquals("When the source is not a number, the method should delegate to the Converter",
                expectedFromString, actualFromString);

        // Verify that the converter was indeed invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, ZonedDateTime.class);
    }
}
