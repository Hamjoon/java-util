package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class BigIntegerConversions_toOffsetDateTime_12_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a known epoch‑second value represented as a BigInteger
        BigInteger epochSeconds = BigInteger.valueOf(1_622_548_800L); // 2021‑06‑01T12:00:00Z

        // Mock a Converter that will be asked to convert the BigInteger to a Long
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(epochSeconds, Long.class)).thenReturn(1_622_548_800L);

        // Mock the ConverterOptions used by the conversion routine (it needs a ZoneId)
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act – invoke the method under test
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(epochSeconds, converter);

        // Assert – the result must match the OffsetDateTime built from the same epoch second in UTC
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(1_622_548_800L), ZoneOffset.UTC);
        assertEquals("The converted OffsetDateTime does not match the expected value", expected, result);

        // Additional sanity check: passing null should yield null (the method is expected to be null‑safe)
        assertNull("Conversion of a null source should return null",
                BigIntegerConversions.toOffsetDateTime(null, converter));
    }
}
