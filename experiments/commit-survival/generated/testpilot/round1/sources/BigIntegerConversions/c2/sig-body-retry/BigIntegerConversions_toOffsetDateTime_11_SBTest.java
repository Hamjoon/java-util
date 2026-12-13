package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link BigIntegerConversions#toOffsetDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toOffsetDateTime_11_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – create a mock Converter that will return a known ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        // The conversion code reads the zone from converter.getOptions().getZoneId()
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(converter.getOptions()).thenReturn(options);

        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act – invoke the method under test
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(
                new BigInteger("12345678901234567890"), converter);

        // Assert – the result should be the OffsetDateTime derived from the stubbed ZonedDateTime
        assertEquals(expectedZdt.toOffsetDateTime(), result);
    }
}
