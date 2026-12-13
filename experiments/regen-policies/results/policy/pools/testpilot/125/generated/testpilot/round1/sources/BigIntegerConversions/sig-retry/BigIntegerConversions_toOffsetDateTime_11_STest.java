package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class BigIntegerConversions_toOffsetDateTime_11_STest {

    @Test
    public void testToOffsetDateTime() {
        // ----- happy‑path conversion -------------------------------------------------
        // a known epoch‑second value (2021‑06‑01T00:00:00Z)
        BigInteger epochSeconds = new BigInteger("1622548800");

        // mock the Converter and its options (the conversion code expects a non‑null options object)
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // the library is expected to ask the Converter for a Long representation
        Mockito.when(mockConverter.convert(epochSeconds, Long.class)).thenReturn(1622548800L);

        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(epochSeconds, mockConverter);

        assertNotNull("Result should not be null for a valid conversion", odt);
        // verify that the instant inside the OffsetDateTime matches the supplied epoch seconds
        assertEquals("Epoch seconds should be preserved", 1622548800L, odt.toInstant().getEpochSecond());

        // ----- null handling ---------------------------------------------------------
        // simulate the Converter returning null (e.g., unsupported input)
        BigInteger anyNumber = new BigInteger("12345");
        Mockito.when(mockConverter.convert(anyNumber, Long.class)).thenReturn(null);

        OffsetDateTime nullResult = BigIntegerConversions.toOffsetDateTime(anyNumber, mockConverter);

        assertNull("Result should be null when the underlying conversion yields null", nullResult);
    }
}
