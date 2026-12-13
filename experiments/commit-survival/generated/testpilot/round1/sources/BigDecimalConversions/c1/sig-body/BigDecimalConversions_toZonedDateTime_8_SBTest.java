package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class BigDecimalConversions_toZonedDateTime_8_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a BigDecimal representing epoch seconds with nanosecond fraction
        BigDecimal epochDecimal = new BigDecimal("1622548800.123456789"); // 2021‑06‑01T12:00:00.123456789Z

        // Expected Instant and ZonedDateTime (using UTC zone)
        Instant expectedInstant = Instant.ofEpochSecond(1622548800L, 123456789L);
        ZoneId utc = ZoneId.of("UTC");
        ZonedDateTime expectedZdt = expectedInstant.atZone(utc);

        // Mock Converter and its options to return the desired ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(utc);

        // Act – invoke the method under test
        ZonedDateTime actualZdt = BigDecimalConversions.toZonedDateTime(epochDecimal, mockConverter);

        // Assert – the result matches the expected ZonedDateTime
        assertEquals("ZonedDateTime should be converted correctly from BigDecimal",
                expectedZdt, actualZdt);
    }
}
