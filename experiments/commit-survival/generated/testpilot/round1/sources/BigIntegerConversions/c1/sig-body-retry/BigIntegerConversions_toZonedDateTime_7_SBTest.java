package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.math.BigInteger;

/**
 * Tests for {@link BigIntegerConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toZonedDateTime_7_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a known instant and a mock Converter that supplies a specific ZoneId
        Instant instant = Instant.parse("2023-03-15T12:34:56Z");
        ZoneId expectedZone = ZoneId.of("America/New_York");

        // Convert the instant to a BigInteger representing epoch milliseconds
        BigInteger epochMillis = BigInteger.valueOf(instant.toEpochMilli());

        // Mock the Converter and its options
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(expectedZone);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act – invoke the method under test
        ZonedDateTime result = BigIntegerConversions.toZonedDateTime(epochMillis, converter);

        // Assert – the result should be the same instant at the mocked zone
        ZonedDateTime expected = instant.atZone(expectedZone);
        assertEquals("ZonedDateTime should be the instant at the converter's zone", expected, result);
    }
}
